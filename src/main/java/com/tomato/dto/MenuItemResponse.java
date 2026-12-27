package com.tomato.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MenuItemResponse(

        Long id,

        Long restaurantId,

        String restaurantName,

        String name,

        String description,

        BigDecimal price,

        String category,

        String foodType,

        boolean available,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {}