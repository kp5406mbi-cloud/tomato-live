package com.tomato.dto;

import com.tomato.enums.PaymentMethod;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record CreateOrderRequest(

        @NotNull(message = "Restaurant ID is required")
        Long restaurantId,

        @NotBlank(message = "Delivery address is required")
        @Size(max = 500, message = "Delivery address cannot exceed 500 characters")
        String deliveryAddress,

        @NotNull(message = "Delivery latitude is required")
        @DecimalMin(value = "-90.0", message = "Latitude must be at least -90")
        @DecimalMax(value = "90.0", message = "Latitude must be at most 90")
        BigDecimal deliveryLatitude,

        @NotNull(message = "Delivery longitude is required")
        @DecimalMin(value = "-180.0", message = "Longitude must be at least -180")
        @DecimalMax(value = "180.0", message = "Longitude must be at most 180")
        BigDecimal deliveryLongitude,

        @NotNull(message = "Payment method is required")
        PaymentMethod paymentMethod,

        @Size(max = 1000, message = "Special instructions cannot exceed 1000 characters")
        String specialInstructions,

        @NotEmpty(message = "Order must contain at least one item")
        @Valid
        List<OrderItemRequest> items

) {}