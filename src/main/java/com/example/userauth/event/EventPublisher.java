package com.example.userauth.event;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class EventPublisher {
    @Autowired
    private RabbitTemplate rabbitTemplate;

    public void publishRegistrationEvent(String email) {
        rabbitTemplate.convertAndSend(RabbitMQConfig.REGISTRATION_QUEUE, "User registered: " + email);
    }

    public void publishLoginEvent(String email) {
        rabbitTemplate.convertAndSend(RabbitMQConfig.LOGIN_QUEUE, "User logged in: " + email);
    }
}
