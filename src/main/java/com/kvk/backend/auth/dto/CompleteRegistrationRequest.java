package com.kvk.backend.auth.dto;

/**
 * Запрос на завершение регистрации (выбор роли после верификации).
 */
public record CompleteRegistrationRequest(String email, String role) {}
