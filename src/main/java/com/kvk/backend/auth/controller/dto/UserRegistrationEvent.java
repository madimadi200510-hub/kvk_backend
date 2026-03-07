package com.kvk.backend.auth.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Событие регистрации пользователя для публикации через RabbitMQ.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserRegistrationEvent implements Serializable {
    private String userId;
    private String email;
    private String role;
    private String referralCode;
}
