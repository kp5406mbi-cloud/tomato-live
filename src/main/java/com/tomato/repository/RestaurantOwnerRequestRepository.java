package com.tomato.repository;

import com.tomato.entity.RestaurantOwnerRequest;
import com.tomato.enums.OwnerRequestStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RestaurantOwnerRequestRepository
        extends JpaRepository<RestaurantOwnerRequest, Long> {

    List<RestaurantOwnerRequest> findByUserId(Long userId);

    List<RestaurantOwnerRequest> findByStatus(
            OwnerRequestStatus status
    );

    boolean existsByUserIdAndStatus(
            Long userId,
            OwnerRequestStatus status
    );
}