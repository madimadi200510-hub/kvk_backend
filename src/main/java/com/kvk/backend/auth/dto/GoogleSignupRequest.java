package com.kvk.backend.auth.dto;

/**
 * Запрос на завершение Google SSO регистрации (выбор роли).
 */
public record GoogleSignupRequest(String signupToken, String role, String referralCode) {}
