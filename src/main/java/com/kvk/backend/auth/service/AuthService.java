package com.kvk.backend.auth.service;

import com.kvk.backend.auth.dto.*;
import com.kvk.backend.exception.InputException;
import com.kvk.backend.security.JwtTokenProvider;
import com.kvk.backend.security.TokenBlacklistService;
import com.kvk.backend.user.entity.Role;
import com.kvk.backend.user.entity.User;
import com.kvk.backend.user.entity.UserRole;
import com.kvk.backend.user.repository.UserRepository;
import com.kvk.backend.user.repository.UserRoleRepository;
import com.kvk.backend.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.UUID;

/**
 * Сервис аутентификации — логин, регистрация, рефреш токен, логаут.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final TokenBlacklistService tokenBlacklistService;
    private final UserService userService;

    /**
     * Регистрация нового пользователя (multi-step).
     * Создаёт GUEST → отправляет OTP → пользователь верифицирует email → выбирает роль.
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) throws InputException {
        User user = userService.createGuest(request);

        String roleName = user.getUserRole() != null ? user.getUserRole().getRole().name() : null;
        String accessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getEmail(), roleName);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getId());

        return new AuthResponse(accessToken, refreshToken, toUserResponse(user));
    }

    /**
     * Логин пользователя.
     */
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Bad credentials"));

        String roleName = user.getUserRole() != null ? user.getUserRole().getRole().name() : null;
        String accessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getEmail(), roleName);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getId());

        return new AuthResponse(accessToken, refreshToken, toUserResponse(user));
    }

    /**
     * Обновление access token по refresh token.
     */
    public AuthResponse refreshToken(String refreshToken) {
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new BadCredentialsException("Invalid refresh token");
        }

        UUID userId = jwtTokenProvider.getUserIdFromToken(refreshToken);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BadCredentialsException("User not found"));

        String roleName = user.getUserRole() != null ? user.getUserRole().getRole().name() : null;
        String newAccessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getEmail(), roleName);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(user.getId());

        return new AuthResponse(newAccessToken, newRefreshToken, toUserResponse(user));
    }

    /**
     * Логаут — blacklist access token JTI в Redis.
     */
    public void logout(String token) {
        String jti = jwtTokenProvider.getJtiFromToken(token);
        Date expiration = jwtTokenProvider.getExpirationDateFromToken(token);
        long ttlSeconds = (expiration.getTime() - System.currentTimeMillis()) / 1000;

        if (ttlSeconds > 0) {
            tokenBlacklistService.blacklist(jti, ttlSeconds);
        }
    }

    /**
     * Получить текущего пользователя по ID.
     */
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return toUserResponse(user);
    }

    /**
     * Завершение Google SSO регистрации.
     */
    @Transactional
    public AuthResponse completeGoogleRegistration(GoogleSignupRequest request) throws InputException {
        if (!jwtTokenProvider.validateSignupToken(request.signupToken())) {
            throw new InputException("invalid_signup_token");
        }

        String email = jwtTokenProvider.getEmailFromSignupToken(request.signupToken());
        User user = userService.createGoogleUser(email, request.role(), request.referralCode());

        String roleName = user.getUserRole() != null ? user.getUserRole().getRole().name() : null;
        String accessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getEmail(), roleName);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getId());

        return new AuthResponse(accessToken, refreshToken, toUserResponse(user));
    }

    /**
     * Назначить роль пользователю.
     */
    @Transactional
    public void assignRole(UUID userId, String roleName) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Role role = Role.valueOf(roleName.toUpperCase());

        UserRole userRole = userRoleRepository.findByUserId(userId)
                .orElse(UserRole.builder().user(user).build());
        userRole.setRole(role);
        userRoleRepository.save(userRole);
    }

    // ============================================================
    // HELPERS
    // ============================================================

    private UserResponse toUserResponse(User user) {
        String role = user.getUserRole() != null ? user.getUserRole().getRole().name() : null;

        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .phone(user.getPhone())
                .avatarUrl(user.getAvatarUrl())
                .role(role)
                .isVerified(user.getIsVerified())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
