package com.kvk.backend.user.service;

import com.kvk.backend.auth.dto.OtpSendEvent;
import com.kvk.backend.auth.dto.RegisterRequest;
import com.kvk.backend.auth.dto.UserRegistrationEvent;
import com.kvk.backend.config.RabbitMQConfig;
import com.kvk.backend.exception.InputException;
import com.kvk.backend.user.entity.Role;
import com.kvk.backend.user.entity.User;
import com.kvk.backend.user.entity.UserRole;
import com.kvk.backend.user.entity.UserStatus;
import com.kvk.backend.user.repository.UserRepository;
import com.kvk.backend.user.repository.UserRoleRepository;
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

    private static final String OTP_PREFIX = "otp:";
    private static final String RESET_OTP_PREFIX = "reset_otp:";

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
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

        // Validate requested role
        String requestedRoleName = request.getRequestedRole() != null
                ? request.getRequestedRole().toUpperCase()
                : "CUSTOMER";

        Role requestedRole;
        try {
            requestedRole = Role.valueOf(requestedRoleName);
            if (requestedRole == Role.GUEST || requestedRole == Role.ADMIN) {
                throw new InputException("cannot_register_as_guest_or_admin");
            }
        } catch (IllegalArgumentException e) {
            throw new InputException("invalid_requested_role", requestedRoleName);
        }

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

        // Assign GUEST role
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

        user.setStatus(UserStatus.VERIFIED);
        user.setIsVerified(true);
        userRepository.save(user);
        redisTemplate.delete(OTP_PREFIX + email);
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

    // ============================================================
    // GOOGLE SSO
    // ============================================================

    /**
     * Поиск пользователя по email после OAuth2 login.
     */
    @Transactional(readOnly = true)
    public User processOAuthPostLogin(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    /**
     * Создание пользователя через Google SSO.
     */
    @Transactional
    public User createGoogleUser(String email, String roleName, String referralCode) throws InputException {
        if (userRepository.existsByEmail(email)) {
            throw new InputException("user_already_exists");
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

        User newUser = User.builder()
                .email(email)
                .password(passwordEncoder.encode(UUID.randomUUID().toString())) // Random password
                .fullName(email.split("@")[0]) // Default name from email
                .isVerified(true)
                .isDeleted(false)
                .status(UserStatus.ACTIVE)
                .targetRole(role.name())
                .referredByCode(referralCode)
                .build();

        newUser = userRepository.save(newUser);

        // Assign role
        UserRole userRole = UserRole.builder()
                .user(newUser)
                .role(role)
                .build();
        userRoleRepository.save(userRole);
        newUser.setUserRole(userRole);

        // Publish registration event
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_USER_REGISTRATION,
                RabbitMQConfig.ROUTING_KEY_USER_REGISTRATION,
                new UserRegistrationEvent(
                        newUser.getId().toString(),
                        email,
                        role.name(),
                        referralCode));

        return newUser;
    }
}
