package com.kvk.backend.auth.controller.dto;

/**
 * Запрос на установку нового пароля после сброса.
 */
public record ResetPasswordRequest(String email, String code, String newPassword) {}
