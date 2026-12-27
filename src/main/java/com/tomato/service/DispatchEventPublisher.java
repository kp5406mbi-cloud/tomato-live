package com.tomato.service;

import com.tomato.config.RabbitMQConfig;
import com.tomato.dto.DispatchRequestedEvent;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.event.TransactionPhase;

@Component
public class DispatchEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public DispatchEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void publishDispatchRequest(
            DispatchRequestedEvent event
    ) {

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.DISPATCH_EXCHANGE,
                RabbitMQConfig.DISPATCH_ROUTING_KEY,
                event.orderId().toString()
        );

        System.out.println(
                "Dispatch request published for order ID: "
                        + event.orderId()
        );
    }
}