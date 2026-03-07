package com.kvk.backend.auth.controller.dto;

/**
 * Запрос на верификацию email по OTP коду.
 */
public record VerifyEmailRequest(String email, String code) {}
