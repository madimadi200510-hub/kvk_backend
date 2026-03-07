package com.kvk.backend.auth.service;

import com.kvk.backend.auth.controller.dto.OtpSendEvent;
import com.kvk.backend.auth.controller.dto.RegisterRequest;
import com.kvk.backend.auth.controller.dto.UserRegistrationEvent;
import com.kvk.backend.config.RabbitMQConfig;
import com.kvk.backend.exception.InputException;
import com.kvk.backend.auth.model.role.Role;
import com.kvk.backend.auth.model.user.User;
import com.kvk.backend.auth.model.user_role.UserRole;
import com.kvk.backend.auth.model.user.UserStatus;
import com.kvk.backend.auth.repository.UserRepository;
import com.kvk.backend.auth.repository.UserRoleRepository;
import com.kvk.backend.model.minio.MinioFile;
import com.kvk.backend.service.MinioService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

/**
 * Сервис пользователей — OTP регистрация, верификация email,
 * восстановление пароля, смена пароля, назначение ролей, Google SSO.
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;
    private final RedisTemplate<String, String> redisTemplate;
    private final RabbitTemplate rabbitTemplate;
    private final MinioService minioService;

    private static final String OTP_PREFIX = "otp:";
    private static final String RESET_OTP_PREFIX = "reset_otp:";

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public User findById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found: " + id));
    }

    public java.util.List<User> findAllUsers() {
        return userRepository.findAll();
    }

    @Transactional
    public void updateUserStatus(UUID userId, UserStatus newStatus) {
        User user = findById(userId);
        user.setStatus(newStatus);
        userRepository.save(user);
    }

    @Transactional
    public void updateAvatar(UUID userId, Long minioFileId) throws InputException {
        User user = findById(userId);
        MinioFile file = minioService.findById(minioFileId);
        String fileUrl = minioService.getFileUrl(file);

        user.setAvatarUrl(fileUrl);
        userRepository.save(user);
    }

    // ============================================================
    // MULTI-STEP REGISTRATION: Register → Verify Email → Complete
    // ============================================================

    /**
     * Шаг 1: Регистрация GUEST пользователя + отправка OTP.
     */
    @Transactional
    public User createGuest(RegisterRequest request) throws InputException {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new InputException("user_already_exists");
        }

        // requestedRole is validated as enum by RegisterRequest — safe to use directly
        Role requestedRole = Role.valueOf(request.getRequestedRole().name());

        // Create user with GUEST role and PENDING status
        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .isVerified(false)
                .status(UserStatus.PENDING)
                .isDeleted(false)
                .targetRole(requestedRole.name())
                .referredByCode(request.getReferredBy())
                .build();

        user = userRepository.save(user);

        // Assign GUEST role initially (becomes requestedRole after email verification)
        UserRole guestRole = UserRole.builder()
                .user(user)
                .role(Role.GUEST)
                .build();
        userRoleRepository.save(guestRole);
        user.setUserRole(guestRole);

        // Generate and send OTP via RabbitMQ
        sendOtp(request.getEmail());

        return user;
    }

    /**
     * Шаг 2: Верификация email по OTP коду.
     */
    @Transactional
    public void verifyEmail(String email, String code) throws InputException {
        String storedOtp = redisTemplate.opsForValue().get(OTP_PREFIX + email);
        if (storedOtp == null || !storedOtp.equals(code)) {
            throw new InputException("invalid_otp");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new InputException("user_not_found"));

        user.setIsVerified(true);

        // Auto-complete registration using the targetRole set at signup
        String targetRoleName = user.getTargetRole();
        Role finalRole;
        try {
            finalRole = Role.valueOf(targetRoleName);
        } catch (Exception e) {
            finalRole = Role.CUSTOMER; // fallback
        }

        // Promote from GUEST to final role
        if (user.getUserRole() != null) {
            user.getUserRole().setRole(finalRole);
            userRoleRepository.save(user.getUserRole());
        } else {
            UserRole userRole = UserRole.builder()
                    .user(user)
                    .role(finalRole)
                    .build();
            userRoleRepository.save(userRole);
            user.setUserRole(userRole);
        }

        // CUSTOMER → immediately ACTIVE
        // CONTRACTOR / SUPERVISOR → VERIFIED (requires manual activation)
        if (finalRole == Role.CUSTOMER) {
            user.setStatus(UserStatus.ACTIVE);
        } else {
            user.setStatus(UserStatus.VERIFIED);
        }

        user.setIsVerified(true);
        userRepository.save(user);
        redisTemplate.delete(OTP_PREFIX + email);

        // Publish registration event only for immediately active users
        if (finalRole == Role.CUSTOMER) {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE_USER_REGISTRATION,
                    RabbitMQConfig.ROUTING_KEY_USER_REGISTRATION,
                    new UserRegistrationEvent(
                            user.getId().toString(),
                            user.getEmail(),
                            finalRole.name(),
                            user.getReferredByCode()));
        }
    }

    /**
     * Шаг 3: Завершение регистрации — установка финальной роли, активация.
     */
    @Transactional
    public void completeRegistration(String email, String roleName) throws InputException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new InputException("user_not_found"));

        if (user.getStatus() != UserStatus.VERIFIED) {
            throw new InputException("user_not_verified");
        }

        Role role;
        try {
            role = Role.valueOf(roleName.toUpperCase());
            if (role == Role.ADMIN || role == Role.GUEST) {
                throw new InputException("invalid_role", roleName);
            }
        } catch (IllegalArgumentException e) {
            throw new InputException("invalid_role", roleName);
        }

        // Update role from GUEST to target
        if (user.getUserRole() != null) {
            user.getUserRole().setRole(role);
            userRoleRepository.save(user.getUserRole());
        } else {
            UserRole userRole = UserRole.builder()
                    .user(user)
                    .role(role)
                    .build();
            userRoleRepository.save(userRole);
            user.setUserRole(userRole);
        }

        user.setStatus(UserStatus.ACTIVE);
        user.setTargetRole(role.name());
        userRepository.save(user);

        // Publish registration event
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_USER_REGISTRATION,
                RabbitMQConfig.ROUTING_KEY_USER_REGISTRATION,
                new UserRegistrationEvent(
                        user.getId().toString(),
                        user.getEmail(),
                        role.name(),
                        user.getReferredByCode()));
    }

    // ============================================================
    // USER ACTIVATION (by SUPERVISOR / ADMIN)
    // ============================================================

    /**
     * Activate a VERIFIED user.
     * - SUPERVISOR can activate CONTRACTOR users
     * - ADMIN can activate CONTRACTOR and SUPERVISOR users
     */
    @Transactional
    public void activateUser(UUID targetUserId, Role actorRole) throws InputException {
        User target = userRepository.findById(targetUserId)
                .orElseThrow(() -> new InputException("user_not_found"));

        if (target.getStatus() != UserStatus.VERIFIED) {
            throw new InputException("user_not_in_verified_state");
        }

        Role targetRole = target.getUserRole() != null
                ? target.getUserRole().getRole()
                : null;

        if (targetRole == null) {
            throw new InputException("user_has_no_role");
        }

        // Permission rules
        boolean allowed = switch (actorRole) {
            case SUPERVISOR -> targetRole == Role.CONTRACTOR;
            case ADMIN -> targetRole == Role.CONTRACTOR || targetRole == Role.SUPERVISOR;
            default -> false;
        };

        if (!allowed) {
            throw new InputException("not_allowed_to_activate_this_role");
        }

        target.setStatus(UserStatus.ACTIVE);
        userRepository.save(target);

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_USER_REGISTRATION,
                RabbitMQConfig.ROUTING_KEY_USER_REGISTRATION,
                new UserRegistrationEvent(
                        target.getId().toString(),
                        target.getEmail(),
                        targetRole.name(),
                        target.getReferredByCode()));
    }

    // ============================================================
    // OTP MANAGEMENT
    // ============================================================

    /**
     * Повторная отправка OTP кода.
     */
    @Transactional(readOnly = true)
    public void resendOtp(String email) throws InputException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new InputException("user_not_found"));

        if (user.getStatus() != UserStatus.PENDING) {
            throw new InputException("user_already_verified");
        }

        sendOtp(email);
    }

    private void sendOtp(String email) {
        String otp = String.format("%06d", new Random().nextInt(999999));
        redisTemplate.opsForValue().set(OTP_PREFIX + email, otp, Duration.ofMinutes(5));

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_USER_REGISTRATION,
                RabbitMQConfig.ROUTING_KEY_OTP_SEND,
                new OtpSendEvent(email, otp));
    }

    // ============================================================
    // PASSWORD RESET
    // ============================================================

    /**
     * Запрос на сброс пароля — отправка OTP.
     */
    @Transactional(readOnly = true)
    public void requestPasswordReset(String email) throws InputException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new InputException("user_not_found"));

        if (Boolean.TRUE.equals(user.getIsDeleted())) {
            throw new InputException("user_deleted");
        }

        String otp = String.format("%06d", new Random().nextInt(999999));
        redisTemplate.opsForValue().set(RESET_OTP_PREFIX + email, otp, Duration.ofMinutes(15));

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_USER_REGISTRATION,
                RabbitMQConfig.ROUTING_KEY_OTP_SEND,
                new OtpSendEvent(email, otp));
    }

    /**
     * Проверка кода сброса пароля.
     */
    public void verifyPasswordReset(String email, String code) throws InputException {
        String storedOtp = redisTemplate.opsForValue().get(RESET_OTP_PREFIX + email);
        if (storedOtp == null || !storedOtp.equals(code)) {
            throw new InputException("invalid_otp");
        }
    }

    /**
     * Установка нового пароля.
     */
    @Transactional
    public void resetPassword(String email, String code, String newPassword) throws InputException {
        verifyPasswordReset(email, code);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new InputException("user_not_found"));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        redisTemplate.delete(RESET_OTP_PREFIX + email);
    }

    /**
     * Смена пароля авторизованным пользователем.
     */
    @Transactional
    public void changePassword(UUID userId, String oldPassword, String newPassword) throws InputException {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new InputException("user_not_found"));

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new InputException("invalid_old_password");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

}
