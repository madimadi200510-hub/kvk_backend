package com.kvk.backend.auth.model.role;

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
