package com.kvk.backend.auth.dto;

/**
 * Запрос на сброс пароля (отправка OTP).
 */
public record ForgotPasswordRequest(String email) {}
