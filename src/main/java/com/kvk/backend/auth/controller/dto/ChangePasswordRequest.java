package com.kvk.backend.auth.controller.dto;

/**
 * Запрос на смену пароля авторизованным пользователем.
 */
public record ChangePasswordRequest(String oldPassword, String newPassword) {}
