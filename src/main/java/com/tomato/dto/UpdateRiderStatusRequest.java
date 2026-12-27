package com.tomato.dto;

import com.tomato.enums.RiderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateRiderStatusRequest(

        @NotNull(message = "Rider status is required")
        RiderStatus status

) {}