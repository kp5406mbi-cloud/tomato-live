package com.tomato.controller;

import com.tomato.dto.OwnerRequestResponseDTO;
import com.tomato.service.RestaurantOwnerAdminService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/restaurant-requests")
public class RestaurantOwnerAdminController {

    private final RestaurantOwnerAdminService adminService;

    public RestaurantOwnerAdminController(
            RestaurantOwnerAdminService adminService
    ) {
        this.adminService = adminService;
    }

    // View all pending restaurant-owner applications
    @GetMapping("/pending")
    public ResponseEntity<List<OwnerRequestResponseDTO>>
    getPendingRequests() {

        return ResponseEntity.ok(
                adminService.getPendingRequests()
        );
    }

    // Approve an application
    @PutMapping("/{id}/approve")
    public ResponseEntity<OwnerRequestResponseDTO> approveRequest(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                adminService.approveRequest(id)
        );
    }

    // Reject an application
    @PutMapping("/{id}/reject")
    public ResponseEntity<OwnerRequestResponseDTO> rejectRequest(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                adminService.rejectRequest(id)
        );
    }
}