package com.tomato.service;

import com.tomato.dto.RestaurantRequest;
import com.tomato.dto.RestaurantResponse;
import com.tomato.entity.AppUser;
import com.tomato.entity.Restaurant;
import com.tomato.enums.Role;
import com.tomato.repository.RestaurantRepository;
import com.tomato.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;

    public RestaurantService(
            RestaurantRepository restaurantRepository,
            UserRepository userRepository
    ) {
        this.restaurantRepository = restaurantRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public RestaurantResponse createRestaurant(
            RestaurantRequest request,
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
                    "Only restaurant owners can create restaurants"
            );
        }

        Restaurant restaurant = new Restaurant();

        restaurant.setName(request.name().trim());
        restaurant.setDescription(request.description());
        restaurant.setAddress(request.address().trim());
        restaurant.setCity(request.city().trim());
        restaurant.setPhone(request.phone().trim());
        restaurant.setImageUrl(request.imageUrl());
        restaurant.setOwner(owner);
        restaurant.setActive(true);

        Restaurant savedRestaurant =
                restaurantRepository.save(restaurant);

        return mapToResponse(savedRestaurant);
    }

    @Transactional(readOnly = true)
    public List<RestaurantResponse> getAllActiveRestaurants() {

        return restaurantRepository.findByActiveTrue()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RestaurantResponse getRestaurantById(Long restaurantId) {

        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .filter(Restaurant::isActive)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Restaurant not found"
                ));

        return mapToResponse(restaurant);
    }

    @Transactional(readOnly = true)
    public List<RestaurantResponse> getRestaurantsByCity(String city) {

        return restaurantRepository
                .findByCityIgnoreCaseAndActiveTrue(city.trim())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RestaurantResponse> searchRestaurants(String name) {

        return restaurantRepository
                .findByNameContainingIgnoreCaseAndActiveTrue(name.trim())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RestaurantResponse> getMyRestaurants(String ownerEmail) {

        AppUser owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Owner not found"
                ));

        if (owner.getRole() != Role.RESTAURANT) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only restaurant owners can access this resource"
            );
        }

        return restaurantRepository.findByOwnerId(owner.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public RestaurantResponse updateRestaurant(
            Long restaurantId,
            RestaurantRequest request,
            String ownerEmail
    ) {

        Restaurant restaurant = getOwnedRestaurant(
                restaurantId,
                ownerEmail
        );

        restaurant.setName(request.name().trim());
        restaurant.setDescription(request.description());
        restaurant.setAddress(request.address().trim());
        restaurant.setCity(request.city().trim());
        restaurant.setPhone(request.phone().trim());
        restaurant.setImageUrl(request.imageUrl());

        Restaurant updatedRestaurant =
                restaurantRepository.save(restaurant);

        return mapToResponse(updatedRestaurant);
    }

    @Transactional
    public RestaurantResponse updateRestaurantStatus(
            Long restaurantId,
            boolean active,
            String ownerEmail
    ) {

        Restaurant restaurant = getOwnedRestaurant(
                restaurantId,
                ownerEmail
        );

        restaurant.setActive(active);

        Restaurant updatedRestaurant =
                restaurantRepository.save(restaurant);

        return mapToResponse(updatedRestaurant);
    }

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
                    "Only restaurant owners can perform this operation"
            );
        }

        return restaurantRepository
                .findByIdAndOwnerId(restaurantId, owner.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Restaurant not found or you do not own this restaurant"
                ));
    }

    private RestaurantResponse mapToResponse(Restaurant restaurant) {

        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getDescription(),
                restaurant.getAddress(),
                restaurant.getCity(),
                restaurant.getPhone(),
                restaurant.getImageUrl(),
                restaurant.isActive(),
                restaurant.getOwner().getId(),
                restaurant.getOwner().getFullName(),
                restaurant.getCreatedAt()
        );
    }
}