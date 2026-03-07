package com.kvk.backend.auth.controller.dto;

/**
 * Запрос на проверку кода сброса пароля.
 */
public record VerifyResetCodeRequest(String email, String code) {}
