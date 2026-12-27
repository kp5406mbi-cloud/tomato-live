package com.tomato.dto;

import jakarta.validation.constraints.NotNull;

public record RestaurantStatusRequest(

        @NotNull(message = "Active status is required")
        Boolean active

) {}