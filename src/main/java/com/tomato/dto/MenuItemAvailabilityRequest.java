package com.tomato.dto;

import jakarta.validation.constraints.NotNull;

public record MenuItemAvailabilityRequest(

        @NotNull(message = "Availability status is required")
        Boolean available

) {}