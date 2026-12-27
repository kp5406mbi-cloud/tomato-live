package com.tomato.config;

import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class RabbitMQStartupCheck implements CommandLineRunner {

    private final RabbitAdmin rabbitAdmin;

    public RabbitMQStartupCheck(RabbitAdmin rabbitAdmin) {
        this.rabbitAdmin = rabbitAdmin;
    }

    @Override
    public void run(String... args) {
        System.out.println("Testing RabbitMQ connection...");

        try {
            rabbitAdmin.initialize();
            System.out.println("RabbitMQ initialization successful!");
        } catch (Exception e) {
            System.err.println("RabbitMQ initialization failed!");
            e.printStackTrace();
        }
    }
}