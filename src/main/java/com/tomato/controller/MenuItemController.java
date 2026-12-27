package com.tomato.controller;

import com.tomato.dto.MenuItemAvailabilityRequest;
import com.tomato.dto.MenuItemRequest;
import com.tomato.dto.MenuItemResponse;
import com.tomato.enums.FoodType;
import com.tomato.service.MenuItemService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class MenuItemController {

    private final MenuItemService menuItemService;

    public MenuItemController(MenuItemService menuItemService) {
        this.menuItemService = menuItemService;
    }

    // Add menu item (restaurant owner only)
    @PostMapping("/restaurants/{restaurantId}/menu")
    public ResponseEntity<MenuItemResponse> createMenuItem(
            @PathVariable Long restaurantId,
            @Valid @RequestBody MenuItemRequest request,
            Authentication authentication
    ) {
        MenuItemResponse response =
                menuItemService.createMenuItem(
                        restaurantId,
                        request,
                        authentication.getName()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Get available menu items (public)
    @GetMapping("/restaurants/{restaurantId}/menu")
    public ResponseEntity<List<MenuItemResponse>> getRestaurantMenu(
            @PathVariable Long restaurantId
    ) {
        return ResponseEntity.ok(
                menuItemService.getRestaurantMenu(restaurantId)
        );
    }

    // Get available menu items by category (public)
    @GetMapping("/restaurants/{restaurantId}/menu/category/{category}")
    public ResponseEntity<List<MenuItemResponse>> getMenuByCategory(
            @PathVariable Long restaurantId,
            @PathVariable String category
    ) {
        return ResponseEntity.ok(
                menuItemService.getMenuByCategory(
                        restaurantId,
                        category
                )
        );
    }

    // Filter available menu items by food type (public)
    @GetMapping("/restaurants/{restaurantId}/menu/food-type/{foodType}")
    public ResponseEntity<List<MenuItemResponse>> getMenuByFoodType(
            @PathVariable Long restaurantId,
            @PathVariable FoodType foodType
    ) {
        return ResponseEntity.ok(
                menuItemService.getMenuByFoodType(
                        restaurantId,
                        foodType
                )
        );
    }

    // Get all menu items, including unavailable ones (owner only)
    @GetMapping("/restaurants/{restaurantId}/menu/manage")
    public ResponseEntity<List<MenuItemResponse>> getMyMenu(
            @PathVariable Long restaurantId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                menuItemService.getMyMenu(
                        restaurantId,
                        authentication.getName()
                )
        );
    }

    // Update menu item details (owner only)
    @PutMapping("/menu-items/{id}")
    public ResponseEntity<MenuItemResponse> updateMenuItem(
            @PathVariable Long id,
            @Valid @RequestBody MenuItemRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                menuItemService.updateMenuItem(
                        id,
                        request,
                        authentication.getName()
                )
        );
    }

    // Delete menu item (owner only)
    @DeleteMapping("/menu-items/{id}")
    public ResponseEntity<Void> deleteMenuItem(
            @PathVariable Long id,
            Authentication authentication
    ) {
        menuItemService.deleteMenuItem(
                id,
                authentication.getName()
        );

        return ResponseEntity.noContent().build();
    }

    // Update menu item availability (owner only)
    @PatchMapping("/menu-items/{id}/availability")
    public ResponseEntity<MenuItemResponse> updateAvailability(
            @PathVariable Long id,
            @Valid @RequestBody MenuItemAvailabilityRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                menuItemService.updateAvailability(
                        id,
                        request.available(),
                        authentication.getName()
                )
        );
    }
}