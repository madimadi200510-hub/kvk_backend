package com.kvk.backend.auth.controller.dto;

/**
 * Запрос на сброс пароля (отправка OTP).
 */
public record ForgotPasswordRequest(String email) {}
