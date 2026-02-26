package com.kvk.backend.auth.dto;

/**
 * Запрос на повторную отправку OTP кода.
 */
public record ResendCodeRequest(String email) {}
