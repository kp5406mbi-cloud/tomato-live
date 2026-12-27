package com.tomato.controller;

import com.tomato.dto.CreateOrderRequest;
import com.tomato.dto.OrderResponse;
import com.tomato.dto.OrderStatusUpdateRequest;

import com.tomato.service.OrderService;

import jakarta.validation.Valid;
import com.tomato.dto.OrderTrackingResponse;
import org.springframework.http.ResponseEntity;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Place a new order (customer only)
    @PostMapping("/orders")
    public ResponseEntity<OrderResponse> placeOrder(
            @Valid @RequestBody CreateOrderRequest request,
            Authentication authentication
    ) {

        OrderResponse response = orderService.placeOrder(
                request,
                authentication.getName()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Get all orders belonging to the logged-in customer
    @GetMapping("/orders/my")
    public ResponseEntity<List<OrderResponse>> getMyOrders(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                orderService.getMyOrders(authentication.getName())
        );
    }

    // Get a particular customer order
    @GetMapping("/orders/{id}")
    public ResponseEntity<OrderResponse> getMyOrderById(
            @PathVariable Long id,
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                orderService.getMyOrderById(
                        id,
                        authentication.getName()
                )
        );
    }

    // Cancel an order (customer only)
    @PatchMapping("/orders/{id}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(
            @PathVariable Long id,
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                orderService.cancelOrder(
                        id,
                        authentication.getName()
                )
        );
    }

    // Get orders belonging to a restaurant (owner only)
    @GetMapping("/restaurants/{restaurantId}/orders")
    public ResponseEntity<List<OrderResponse>> getRestaurantOrders(
            @PathVariable Long restaurantId,
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                orderService.getRestaurantOrders(
                        restaurantId,
                        authentication.getName()
                )
        );
    }

    // Update restaurant order status (owner only)
    @PatchMapping("/orders/{id}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable Long id,
            @Valid @RequestBody OrderStatusUpdateRequest request,
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                orderService.updateRestaurantOrderStatus(
                        id,
                        request.status(),
                        authentication.getName()
                )
        );
    }

    @GetMapping("/orders/{orderId}/tracking")
    public ResponseEntity<OrderTrackingResponse> getOrderTracking(
            @PathVariable Long orderId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                orderService.getOrderTracking(
                        orderId,
                        authentication.getName()
                )
        );
    }



}