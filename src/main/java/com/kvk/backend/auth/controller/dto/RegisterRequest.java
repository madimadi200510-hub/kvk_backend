package com.kvk.backend.auth.controller.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "Email обязателен")
    @Email(message = "Некорректный формат email")
    private String email;

    @NotBlank(message = "Пароль обязателен")
    @Size(min = 6, message = "Пароль должен быть минимум 6 символов")
    private String password;

    @NotBlank(message = "Имя обязательно")
    private String fullName;

    private String phone;

    /**
     * Запрашиваемая роль при регистрации. Обязательно: CUSTOMER, CONTRACTOR,
     * SUPERVISOR
     */
    @NotNull(message = "requestedRole обязателен (CUSTOMER, CONTRACTOR, SUPERVISOR)")
    private RequestedRole requestedRole;

    /** Реферальный код (необязательно). */
    private String referredBy;
}
