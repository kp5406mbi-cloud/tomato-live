package com.tomato.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OwnerRequestCreateDTO(

        @NotBlank(message = "Business name is required")
        @Size(max = 150)
        String businessName,

        @NotBlank(message = "Business address is required")
        @Size(max = 500)
        String businessAddress,

        @NotBlank(message = "City is required")
        @Size(max = 100)
        String city,

        @NotBlank(message = "Contact number is required")
        @Size(max = 20)
        String contactNumber
) {}