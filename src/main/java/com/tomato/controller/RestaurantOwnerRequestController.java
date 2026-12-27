package com.tomato.controller;

import com.tomato.dto.OwnerRequestCreateDTO;
import com.tomato.dto.OwnerRequestResponseDTO;
import com.tomato.service.RestaurantOwnerRequestService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurant-owner-requests")
public class RestaurantOwnerRequestController {

    private final RestaurantOwnerRequestService requestService;

    public RestaurantOwnerRequestController(
            RestaurantOwnerRequestService requestService
    ) {
        this.requestService = requestService;
    }

    // Submit an application to become a restaurant owner
    @PostMapping
    public ResponseEntity<OwnerRequestResponseDTO> submitRequest(
            @Valid @RequestBody OwnerRequestCreateDTO request,
            Authentication authentication
    ) {
        OwnerRequestResponseDTO response =
                requestService.submitRequest(
                        request,
                        authentication.getName()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // View the authenticated user's applications
    @GetMapping("/my")
    public ResponseEntity<List<OwnerRequestResponseDTO>> getMyRequests(
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                requestService.getMyRequests(
                        authentication.getName()
                )
        );
    }
}