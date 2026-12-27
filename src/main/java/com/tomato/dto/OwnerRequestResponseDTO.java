package com.tomato.dto;

import java.time.LocalDateTime;

public record OwnerRequestResponseDTO(
        Long id,
        Long userId,
        String userName,
        String userEmail,
        String businessName,
        String businessAddress,
        String city,
        String contactNumber,
        String status,
        LocalDateTime createdAt,
        LocalDateTime reviewedAt
) {}