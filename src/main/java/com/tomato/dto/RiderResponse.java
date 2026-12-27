package com.tomato.dto;

import com.tomato.enums.RiderStatus;

public record RiderResponse(
        Long riderId,
        Long userId,
        String fullName,
        String email,
        RiderStatus status,
        Integer maxCapacity,
        Integer currentLoad
) {}