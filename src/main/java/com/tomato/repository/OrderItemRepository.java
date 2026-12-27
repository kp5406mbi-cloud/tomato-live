package com.tomato.repository;

import com.tomato.entity.OrderItem;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderItemRepository
        extends JpaRepository<OrderItem, Long> {

    // Retrieve all items belonging to an order
    List<OrderItem> findByOrderId(Long orderId);

}