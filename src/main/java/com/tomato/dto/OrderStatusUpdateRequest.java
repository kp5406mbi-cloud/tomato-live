package com.tomato.dto;

import com.tomato.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record OrderStatusUpdateRequest(

        @NotNull(message = "Order status is required")
        OrderStatus status

) {}