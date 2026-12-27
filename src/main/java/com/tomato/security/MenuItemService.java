package com.tomato.service;

import com.tomato.dto.MenuItemRequest;
import com.tomato.dto.MenuItemResponse;
import com.tomato.entity.AppUser;
import com.tomato.entity.MenuItem;
import com.tomato.entity.Restaurant;
import com.tomato.enums.FoodType;
import com.tomato.enums.Role;
import com.tomato.repository.MenuItemRepository;
import com.tomato.repository.RestaurantRepository;
import com.tomato.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class MenuItemService {

    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;

    public MenuItemService(
            MenuItemRepository menuItemRepository,
            RestaurantRepository restaurantRepository,
            UserRepository userRepository
    ) {
        this.menuItemRepository = menuItemRepository;
        this.restaurantRepository = restaurantRepository;
        this.userRepository = userRepository;
    }

    // Add a menu item (restaurant owner only)
    @Transactional
    public MenuItemResponse createMenuItem(
            Long restaurantId,
            MenuItemRequest request,
            String ownerEmail
    ) {

        Restaurant restaurant = getOwnedRestaurant(
                restaurantId,
                ownerEmail
        );

        String itemName = request.name().trim();

        if (menuItemRepository.existsByRestaurantIdAndNameIgnoreCase(
                restaurantId,
                itemName
        )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A menu item with this name already exists"
            );
        }

        MenuItem menuItem = new MenuItem();

        menuItem.setName(itemName);
        menuItem.setDescription(request.description());
        menuItem.setPrice(request.price());
        menuItem.setCategory(request.category().trim());
        menuItem.setFoodType(request.foodType());
        menuItem.setAvailable(true);
        menuItem.setRestaurant(restaurant);

        MenuItem savedItem = menuItemRepository.save(menuItem);

        return mapToResponse(savedItem);
    }

    // Get all available menu items of an active restaurant (public)
    @Transactional(readOnly = true)
    public List<MenuItemResponse> getRestaurantMenu(
            Long restaurantId
    ) {

        Restaurant restaurant = getActiveRestaurant(restaurantId);

        return menuItemRepository
                .findByRestaurantIdAndAvailableTrue(restaurant.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get available menu items by category (public)
    @Transactional(readOnly = true)
    public List<MenuItemResponse> getMenuByCategory(
            Long restaurantId,
            String category
    ) {

        Restaurant restaurant = getActiveRestaurant(restaurantId);

        return menuItemRepository
                .findByRestaurantIdAndCategoryIgnoreCaseAndAvailableTrue(
                        restaurant.getId(),
                        category.trim()
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Filter available menu items by food type (public)
    @Transactional(readOnly = true)
    public List<MenuItemResponse> getMenuByFoodType(
            Long restaurantId,
            FoodType foodType
    ) {

        Restaurant restaurant = getActiveRestaurant(restaurantId);

        return menuItemRepository
                .findByRestaurantIdAndFoodTypeAndAvailableTrue(
                        restaurant.getId(),
                        foodType
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get all menu items, including unavailable items (owner only)
    @Transactional(readOnly = true)
    public List<MenuItemResponse> getMyMenu(
            Long restaurantId,
            String ownerEmail
    ) {

        getOwnedRestaurant(restaurantId, ownerEmail);

        return menuItemRepository
                .findByRestaurantId(restaurantId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Update menu item details (owner only)
    @Transactional
    public MenuItemResponse updateMenuItem(
            Long menuItemId,
            MenuItemRequest request,
            String ownerEmail
    ) {

        MenuItem menuItem = getOwnedMenuItem(
                menuItemId,
                ownerEmail
        );

        menuItem.setName(request.name().trim());
        menuItem.setDescription(request.description());
        menuItem.setPrice(request.price());
        menuItem.setCategory(request.category().trim());
        menuItem.setFoodType(request.foodType());

        MenuItem updatedItem = menuItemRepository.saveAndFlush(menuItem);

        return mapToResponse(updatedItem);
    }

    // Delete menu item (owner only)
    @Transactional
    public void deleteMenuItem(
            Long menuItemId,
            String ownerEmail
    ) {

        MenuItem menuItem = getOwnedMenuItem(
                menuItemId,
                ownerEmail
        );

        menuItemRepository.delete(menuItem);
    }

    // Update menu item availability (owner only)
    @Transactional
    public MenuItemResponse updateAvailability(
            Long menuItemId,
            boolean available,
            String ownerEmail
    ) {

        MenuItem menuItem = getOwnedMenuItem(
                menuItemId,
                ownerEmail
        );

        menuItem.setAvailable(available);

        MenuItem updatedItem = menuItemRepository.saveAndFlush(menuItem);

        return mapToResponse(updatedItem);
    }

    // Retrieve an active restaurant
    private Restaurant getActiveRestaurant(Long restaurantId) {

        return restaurantRepository.findById(restaurantId)
                .filter(Restaurant::isActive)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Restaurant not found"
                ));
    }

    // Verify restaurant ownership
    private Restaurant getOwnedRestaurant(
            Long restaurantId,
            String ownerEmail
    ) {

        AppUser owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Owner not found"
                ));

        if (owner.getRole() != Role.RESTAURANT) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only restaurant owners can manage menu items"
            );
        }

        return restaurantRepository
                .findByIdAndOwnerId(restaurantId, owner.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Restaurant not found or you do not own this restaurant"
                ));
    }

    // Verify menu item ownership through its restaurant
    private MenuItem getOwnedMenuItem(
            Long menuItemId,
            String ownerEmail
    ) {

        AppUser owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Owner not found"
                ));

        if (owner.getRole() != Role.RESTAURANT) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only restaurant owners can manage menu items"
            );
        }

        MenuItem menuItem = menuItemRepository.findById(menuItemId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Menu item not found"
                ));

        if (!menuItem.getRestaurant().getOwner().getId()
                .equals(owner.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Menu item not found or you do not own its restaurant"
            );
        }

        return menuItem;
    }

    // Convert entity to response DTO
    private MenuItemResponse mapToResponse(MenuItem menuItem) {

        return new MenuItemResponse(
                menuItem.getId(),
                menuItem.getRestaurant().getId(),
                menuItem.getRestaurant().getName(),
                menuItem.getName(),
                menuItem.getDescription(),
                menuItem.getPrice(),
                menuItem.getCategory(),
                menuItem.getFoodType().name(),
                menuItem.isAvailable(),
                menuItem.getCreatedAt(),
                menuItem.getUpdatedAt()
        );
    }
}