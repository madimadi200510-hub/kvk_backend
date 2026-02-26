package com.kvk.backend.auth.dto;

/**
 * Запрос на смену пароля авторизованным пользователем.
 */
public record ChangePasswordRequest(String oldPassword, String newPassword) {}
