package com.kvk.backend.user.entity;

/**
 * Роли пользователей КВК (RBAC).
 * Один пользователь может иметь одну роль.
 * Админы назначаются вручную через SQL.
 */
public enum Role {
    GUEST,
    CUSTOMER,
    CONTRACTOR,
    SUPERVISOR,
    ADMIN
}
