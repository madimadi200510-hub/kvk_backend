package com.kvk.backend.auth.model.user;

/**
 * Статус пользователя в процессе регистрации.
 */
public enum UserStatus {
    PENDING,
    VERIFIED,
    ACTIVE,
    BANNED
}
