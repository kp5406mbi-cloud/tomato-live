package com.tomato.controller;

import com.tomato.dto.RiderResponse;
import com.tomato.dto.UpdateRiderLocationRequest;
import com.tomato.dto.UpdateRiderStatusRequest;
import com.tomato.service.RiderService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/riders/me")
public class RiderController {

    private final RiderService riderService;

    public RiderController(RiderService riderService) {
        this.riderService = riderService;
    }

    @PatchMapping("/status")
    public RiderResponse updateStatus(
            @Valid @RequestBody UpdateRiderStatusRequest request,
            Authentication authentication
    ) {
        return riderService.updateRiderStatus(
                authentication.getName(),
                request.status()
        );
    }

    @PutMapping("/location")
    public RiderResponse updateLocation(
            @Valid @RequestBody UpdateRiderLocationRequest request,
            Authentication authentication
    ) {
        return riderService.updateRiderLocation(
                authentication.getName(),
                request.latitude(),
                request.longitude()
        );
    }

    @PatchMapping("/orders/{orderId}/pickup")
    public ResponseEntity<String> pickupOrder(
            @PathVariable Long orderId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                riderService.pickupOrder(orderId, authentication.getName())
        );
    }

    @PatchMapping("/orders/{orderId}/deliver")
    public ResponseEntity<String> deliverOrder(
            @PathVariable Long orderId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                riderService.deliverOrder(orderId, authentication.getName())
        );
    }
}