package com.kvk.backend.listener;

import com.kvk.backend.auth.controller.dto.OtpSendEvent;
import com.kvk.backend.config.RabbitMQConfig;
import com.kvk.backend.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * RabbitMQ listener — получает OtpSendEvent и отправляет email через EmailService.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OtpNotificationListener {

    private final EmailService emailService;

    @RabbitListener(queues = RabbitMQConfig.QUEUE_OTP_SEND)
    public void handleOtpSend(OtpSendEvent event) {
        log.info("Received OTP send request for: {}", event.getEmail());
        try {
            emailService.sendOtp(event.getEmail(), event.getOtp());
        } catch (Exception e) {
            log.error("Error sending OTP to {}: {}", event.getEmail(), e.getMessage());
        }
    }
}
