package com.tomato.controller;

import com.tomato.dto.RestaurantRequest;
import com.tomato.dto.RestaurantResponse;
import com.tomato.dto.RestaurantStatusRequest;
import com.tomato.service.RestaurantService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    // Get all active restaurants (public)
    @GetMapping
    public ResponseEntity<List<RestaurantResponse>> getAllRestaurants() {

        return ResponseEntity.ok(
                restaurantService.getAllActiveRestaurants()
        );
    }

    // Get restaurants belonging to the logged-in owner
    @GetMapping("/my")
    public ResponseEntity<List<RestaurantResponse>> getMyRestaurants(
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                restaurantService.getMyRestaurants(
                        authentication.getName()
                )
        );
    }

    // Get restaurant by ID (public)
    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurantById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                restaurantService.getRestaurantById(id)
        );
    }

    // Search restaurants by city (public)
    @GetMapping("/city/{city}")
    public ResponseEntity<List<RestaurantResponse>> getRestaurantsByCity(
            @PathVariable String city
    ) {
        return ResponseEntity.ok(
                restaurantService.getRestaurantsByCity(city)
        );
    }

    // Search restaurants by name (public)
    @GetMapping("/search")
    public ResponseEntity<List<RestaurantResponse>> searchRestaurants(
            @RequestParam String name
    ) {
        return ResponseEntity.ok(
                restaurantService.searchRestaurants(name)
        );
    }

    // Create a restaurant (restaurant owner only)
    @PostMapping
    public ResponseEntity<RestaurantResponse> createRestaurant(
            @Valid @RequestBody RestaurantRequest request,
            Authentication authentication
    ) {
        RestaurantResponse response =
                restaurantService.createRestaurant(
                        request,
                        authentication.getName()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Update restaurant details (owner only)
    @PutMapping("/{id}")
    public ResponseEntity<RestaurantResponse> updateRestaurant(
            @PathVariable Long id,
            @Valid @RequestBody RestaurantRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                restaurantService.updateRestaurant(
                        id,
                        request,
                        authentication.getName()
                )
        );
    }

    // Activate or deactivate a restaurant (owner only)
    @PatchMapping("/{id}/status")
    public ResponseEntity<RestaurantResponse> updateRestaurantStatus(
            @PathVariable Long id,
            @Valid @RequestBody RestaurantStatusRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                restaurantService.updateRestaurantStatus(
                        id,
                        request.active(),
                        authentication.getName()
                )
        );
    }
}