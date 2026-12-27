package com.tomato.dto;

import java.time.LocalDateTime;

public record RestaurantResponse(
        Long id,
        String name,
        String description,
        String address,
        String city,
        String phone,
        String imageUrl,
        boolean active,
        Long ownerId,
        String ownerName,
        LocalDateTime createdAt
) {}