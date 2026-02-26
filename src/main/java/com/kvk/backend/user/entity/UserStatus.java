package com.kvk.backend.user.entity;

/**
 * Статус пользователя в процессе регистрации.
 */
public enum UserStatus {
    PENDING,
    VERIFIED,
    ACTIVE,
    BANNED
}
