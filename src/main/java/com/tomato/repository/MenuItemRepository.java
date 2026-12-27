package com.tomato.repository;

import com.tomato.entity.MenuItem;
import com.tomato.enums.FoodType;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {

    // Get all menu items belonging to a restaurant
    List<MenuItem> findByRestaurantId(Long restaurantId);

    // Get available menu items belonging to a restaurant
    List<MenuItem> findByRestaurantIdAndAvailableTrue(Long restaurantId);

    // Get available menu items by category
    List<MenuItem> findByRestaurantIdAndCategoryIgnoreCaseAndAvailableTrue(
            Long restaurantId,
            String category
    );

    // Get menu items by food type
    List<MenuItem> findByRestaurantIdAndFoodTypeAndAvailableTrue(
            Long restaurantId,
            FoodType foodType
    );

    // Find a menu item belonging to a particular restaurant
    Optional<MenuItem> findByIdAndRestaurantId(
            Long menuItemId,
            Long restaurantId
    );

    // Check whether a restaurant already has an item with the same name
    boolean existsByRestaurantIdAndNameIgnoreCase(
            Long restaurantId,
            String name
    );
}