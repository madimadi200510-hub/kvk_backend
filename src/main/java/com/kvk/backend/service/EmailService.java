package com.kvk.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Сервис отправки email (OTP коды для верификации и сброса пароля).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:noreply@kvk.app}")
    private String fromEmail;

    @Async
    public void sendOtp(String to, String code) {
        log.info("Attempting to send OTP to {} from {}", to, fromEmail);
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject("KVK — Код подтверждения");
            message.setText("Ваш код подтверждения: " + code);
            mailSender.send(message);
            log.info("Sent OTP to {}", to);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
            // Fallback for dev: log the code
            log.info("DEV MODE OTP for {}: {}", to, code);
        }
    }
}
