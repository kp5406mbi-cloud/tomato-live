package com.tomato.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderTrackingResponse(
        Long orderId,
        String orderStatus,
        Long riderId,
        String riderName,
        BigDecimal riderLatitude,
        BigDecimal riderLongitude,
        LocalDateTime lastLocationUpdate,
        LocalDateTime assignedAt,
        LocalDateTime deliveredAt,
        Double distanceToDestinationKm,
        Integer estimatedArrivalMinutes,
        String trackingMessage
) {
}