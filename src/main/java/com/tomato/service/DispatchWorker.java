package com.tomato.service;

import com.tomato.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class DispatchWorker {

    private final DispatchService dispatchService;

    public DispatchWorker(DispatchService dispatchService) {
        this.dispatchService = dispatchService;
    }

    @RabbitListener(queues = RabbitMQConfig.DISPATCH_QUEUE)
    public void processDispatchRequest(String orderId) {

        System.out.println(
                "Received dispatch request for order: " + orderId
        );

        dispatchService.dispatchOrder(
                Long.parseLong(orderId)
        );
    }
}