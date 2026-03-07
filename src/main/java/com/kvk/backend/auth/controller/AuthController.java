package com.kvk.backend.auth.controller;

import com.kvk.backend.auth.controller.dto.*;
import com.kvk.backend.auth.service.AuthService;
import com.kvk.backend.auth.model.role.Role;
import com.kvk.backend.auth.model.user.User;
import com.kvk.backend.exception.InputException;
import com.kvk.backend.security.JwtTokenProvider;
import com.kvk.backend.auth.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

/**
 * Auth Controller — регистрация, логин, OTP, пароли, активация пользователей.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Регистрация, логин, OTP, пароли")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;
    private final JwtTokenProvider jwtTokenProvider;

    // ============================================================
    // REGISTRATION
    // ============================================================

    @PostMapping("/register")
    @Operation(summary = "Регистрация (OTP отправлен на email)")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) throws InputException {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/verify-email")
    @Operation(summary = "Верификация email по OTP коду — роль и статус устанавливаются автоматически")
    public ResponseEntity<Map<String, String>> verifyEmail(@RequestBody VerifyEmailRequest request)
            throws InputException {
        userService.verifyEmail(request.email(), request.code());
        return ResponseEntity.ok(Map.of("message", "Email verified successfully"));
    }

    @PostMapping("/resend-code")
    @Operation(summary = "Повторная отправка OTP кода")
    public ResponseEntity<Map<String, String>> resendCode(@RequestBody ResendCodeRequest request)
            throws InputException {
        userService.resendOtp(request.email());
        return ResponseEntity.ok(Map.of("message", "OTP code resent"));
    }

    // ============================================================
    // LOGIN & TOKEN
    // ============================================================

    @PostMapping("/login")
    @Operation(summary = "Логин по email/пароль")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Обновить access token по refresh token")
    public ResponseEntity<AuthResponse> refreshToken(@RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refreshToken(request.getRefreshToken()));
    }

    @PostMapping("/logout")
    @Operation(summary = "Логаут (blacklist текущего access token)")
    public ResponseEntity<Map<String, String>> logout(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        authService.logout(token);
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }

    // ============================================================
    // CURRENT USER
    // ============================================================

    @GetMapping("/me")
    @Operation(summary = "Текущий пользователь")
    public ResponseEntity<UserResponse> getCurrentUser(@AuthenticationPrincipal UserDetails userDetails) {
        UUID userId = UUID.fromString(userDetails.getUsername());
        return ResponseEntity.ok(authService.getCurrentUser(userId));
    }

    // ============================================================
    // PASSWORD RESET
    // ============================================================

    @PostMapping("/forgot-password")
    @Operation(summary = "Запрос на сброс пароля (отправка OTP)")
    public ResponseEntity<Map<String, String>> forgotPassword(@RequestBody ForgotPasswordRequest request)
            throws InputException {
        userService.requestPasswordReset(request.email());
        return ResponseEntity.ok(Map.of("message", "Reset code sent to email"));
    }

    @PostMapping("/verify-reset-code")
    @Operation(summary = "Проверка кода сброса пароля")
    public ResponseEntity<Map<String, String>> verifyResetCode(@RequestBody VerifyResetCodeRequest request)
            throws InputException {
        userService.verifyPasswordReset(request.email(), request.code());
        return ResponseEntity.ok(Map.of("message", "Code verified"));
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Установка нового пароля после сброса")
    public ResponseEntity<Map<String, String>> resetPassword(@RequestBody ResetPasswordRequest request)
            throws InputException {
        userService.resetPassword(request.email(), request.code(), request.newPassword());
        return ResponseEntity.ok(Map.of("message", "Password reset successfully"));
    }

    @PatchMapping("/password")
    @Operation(summary = "Смена пароля авторизованным пользователем")
    public ResponseEntity<Map<String, String>> changePassword(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody ChangePasswordRequest request) throws InputException {
        UUID userId = UUID.fromString(userDetails.getUsername());
        userService.changePassword(userId, request.oldPassword(), request.newPassword());
        return ResponseEntity.ok(Map.of("message", "Password changed successfully"));
    }

    // ============================================================
    // ADMIN: ROLE ASSIGNMENT
    // ============================================================

    @PostMapping("/assign-role")
    @Operation(summary = "Назначить роль пользователю (ADMIN)")
    public ResponseEntity<Map<String, String>> assignRole(@RequestBody Map<String, String> body) {
        UUID userId = UUID.fromString(body.get("userId"));
        String role = body.get("role");
        authService.assignRole(userId, role);
        return ResponseEntity.ok(Map.of("message", "Role assigned"));
    }

    // ============================================================
    // USER ACTIVATION (SUPERVISOR activates CONTRACTOR, ADMIN activates both)
    // ============================================================

    @PostMapping("/activate/{userId}")
    @Operation(summary = "Активировать пользователя (SUPERVISOR → CONTRACTOR, ADMIN → CONTRACTOR/SUPERVISOR)")
    @PreAuthorize("hasAnyRole('SUPERVISOR', 'ADMIN')")
    public ResponseEntity<Map<String, String>> activateUser(
            @PathVariable UUID userId,
            @AuthenticationPrincipal UserDetails userDetails) throws InputException {
        UUID actorId = UUID.fromString(userDetails.getUsername());
        User actor = userService.findById(actorId);
        Role actorRole = actor.getUserRole().getRole();

        userService.activateUser(userId, actorRole);
        return ResponseEntity.ok(Map.of("message", "User activated successfully"));
    }
}
