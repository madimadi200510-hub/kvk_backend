package com.kvk.backend.auth.dto;

/**
 * Запрос на верификацию email по OTP коду.
 */
public record VerifyEmailRequest(String email, String code) {}
