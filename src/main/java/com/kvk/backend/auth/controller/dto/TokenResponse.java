package com.kvk.backend.auth.controller.dto;

/**
 * Ответ с JWT токенами (без UserResponse — для совместимости с OAuth2 flow).
 */
public record TokenResponse(String accessToken, String refreshToken) {}
