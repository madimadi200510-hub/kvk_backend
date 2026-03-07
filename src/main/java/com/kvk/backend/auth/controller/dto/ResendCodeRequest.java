package com.kvk.backend.auth.controller.dto;

/**
 * Запрос на повторную отправку OTP кода.
 */
public record ResendCodeRequest(String email) {}
