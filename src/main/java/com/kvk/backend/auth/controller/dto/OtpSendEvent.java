package com.kvk.backend.auth.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Событие отправки OTP кода через RabbitMQ.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OtpSendEvent implements Serializable {
    private String email;
    private String otp;
}
