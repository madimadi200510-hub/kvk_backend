package com.kvk.backend.auth.dto;

/**
 * Запрос на установку нового пароля после сброса.
 */
public record ResetPasswordRequest(String email, String code, String newPassword) {}
