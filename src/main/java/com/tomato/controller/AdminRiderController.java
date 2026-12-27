package com.tomato.controller;

import com.tomato.dto.CreateRiderRequest;
import com.tomato.dto.RiderResponse;
import com.tomato.service.RiderService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/riders")
public class AdminRiderController {

    private final RiderService riderService;

    public AdminRiderController(RiderService riderService) {
        this.riderService = riderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RiderResponse createRider(
            @Valid @RequestBody CreateRiderRequest request,
            Authentication authentication
    ) {
        return riderService.createRiderAccount(
                request,
                authentication.getName()
        );
    }
}