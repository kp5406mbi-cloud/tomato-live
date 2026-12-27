package com.tomato.repository;

import com.tomato.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    List<Restaurant> findByActiveTrue();

    List<Restaurant> findByCityIgnoreCaseAndActiveTrue(String city);

    List<Restaurant> findByNameContainingIgnoreCaseAndActiveTrue(String name);

    List<Restaurant> findByOwnerId(Long ownerId);

    List<Restaurant> findByOwnerIdAndActiveTrue(Long ownerId);

    Optional<Restaurant> findByIdAndOwnerId(Long restaurantId, Long ownerId);

    boolean existsByNameIgnoreCaseAndOwnerId(String name, Long ownerId);
}