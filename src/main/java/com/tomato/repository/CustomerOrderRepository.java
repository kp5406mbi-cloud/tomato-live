package com.tomato.repository;

import com.tomato.entity.CustomerOrder;
import com.tomato.enums.OrderStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustomerOrderRepository
        extends JpaRepository<CustomerOrder, Long> {

    // Retrieve all orders placed by a customer
    List<CustomerOrder> findByCustomerIdOrderByCreatedAtDesc(
            Long customerId
    );

    // Retrieve a particular order belonging to a customer
    Optional<CustomerOrder> findByIdAndCustomerId(
            Long orderId,
            Long customerId
    );

    // Retrieve all orders received by a restaurant
    List<CustomerOrder> findByRestaurantIdOrderByCreatedAtDesc(
            Long restaurantId
    );

    // Retrieve orders by restaurant and status
    List<CustomerOrder> findByRestaurantIdAndStatusOrderByCreatedAtDesc(
            Long restaurantId,
            OrderStatus status
    );

    // Retrieve orders by status
    List<CustomerOrder> findByStatusOrderByCreatedAtDesc(
            OrderStatus status
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM CustomerOrder o WHERE o.id = :orderId")
    Optional<CustomerOrder> findByIdForUpdate(
            @Param("orderId") Long orderId
    );
}