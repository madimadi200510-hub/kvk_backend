package com.kvk.backend.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ Configuration — exchange, queue, binding для OTP событий.
 */
@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_USER_REGISTRATION = "user-registration-exchange";
    public static final String ROUTING_KEY_USER_REGISTRATION = "user.registration.created";
    public static final String QUEUE_OTP_SEND = "otp-send-queue";
    public static final String ROUTING_KEY_OTP_SEND = "user.otp.send";

    @Bean
    public TopicExchange userRegistrationExchange() {
        return new TopicExchange(EXCHANGE_USER_REGISTRATION);
    }

    @Bean
    public Queue otpSendQueue() {
        return new Queue(QUEUE_OTP_SEND, true);
    }

    @Bean
    public Binding bindingOtpSend(Queue otpSendQueue, TopicExchange userRegistrationExchange) {
        return BindingBuilder.bind(otpSendQueue).to(userRegistrationExchange).with(ROUTING_KEY_OTP_SEND);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }
}
