package com.tomato.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(

        Long id,

        Long customerId,

        String customerName,

        Long restaurantId,

        String restaurantName,

        String deliveryAddress,

        List<OrderItemResponse> items,

        BigDecimal subtotal,

        BigDecimal deliveryFee,

        BigDecimal totalAmount,

        String status,

        String paymentMethod,

        String paymentStatus,

        String specialInstructions,

        LocalDateTime createdAt,

        LocalDateTime updatedAt,

        LocalDateTime deliveredAt

) {}