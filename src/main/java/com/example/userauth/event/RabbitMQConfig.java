package com.example.userauth.event;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    public static final String REGISTRATION_QUEUE = "user.registration.queue";
    public static final String LOGIN_QUEUE = "user.login.queue";

    @Bean
    public Queue registrationQueue() {
        return new Queue(REGISTRATION_QUEUE, false);
    }

    @Bean
    public Queue loginQueue() {
        return new Queue(LOGIN_QUEUE, false);
    }
}
