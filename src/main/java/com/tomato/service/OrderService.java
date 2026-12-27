package com.tomato.service;

import java.util.stream.Collectors;

import java.time.LocalDateTime;

import com.tomato.dto.CreateOrderRequest;
import com.tomato.dto.OrderItemRequest;
import com.tomato.dto.OrderItemResponse;
import com.tomato.dto.OrderResponse;

import com.tomato.dto.DispatchRequestedEvent;
import org.springframework.context.ApplicationEventPublisher;
import com.tomato.dto.OrderTrackingResponse;
import com.tomato.entity.Rider;

import com.tomato.entity.AppUser;
import com.tomato.entity.CustomerOrder;
import com.tomato.entity.MenuItem;
import com.tomato.entity.OrderItem;
import com.tomato.entity.Restaurant;

import com.tomato.enums.OrderStatus;
import com.tomato.enums.PaymentStatus;
import com.tomato.enums.Role;

import com.tomato.repository.CustomerOrderRepository;
import com.tomato.repository.MenuItemRepository;
import com.tomato.repository.OrderItemRepository;
import com.tomato.repository.RestaurantRepository;
import com.tomato.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class OrderService {

    private static final BigDecimal DELIVERY_FEE =
            new BigDecimal("30.00");

    private static final int MAX_QUANTITY = 50;

    private final CustomerOrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher eventPublisher;

    public OrderService(
            CustomerOrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            MenuItemRepository menuItemRepository,
            RestaurantRepository restaurantRepository,
            UserRepository userRepository,
            ApplicationEventPublisher eventPublisher
    ) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.menuItemRepository = menuItemRepository;
        this.restaurantRepository = restaurantRepository;
        this.userRepository = userRepository;
        this.eventPublisher = eventPublisher;
    }

    // Place a new order (customer only)
    @Transactional
    public OrderResponse placeOrder(
            CreateOrderRequest request,
            String customerEmail
    ) {

        // Retrieve authenticated customer
        AppUser customer = userRepository
                .findByEmail(customerEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer not found"
                ));

        if (customer.getRole() != Role.CUSTOMER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only customers can place orders"
            );
        }

        // Retrieve active restaurant
        Restaurant restaurant = restaurantRepository
                .findById(request.restaurantId())
                .filter(Restaurant::isActive)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Restaurant not found or inactive"
                ));

        BigDecimal subtotal = BigDecimal.ZERO;

        List<OrderItem> orderItems = new ArrayList<>();

        Set<Long> processedMenuItemIds = new HashSet<>();

        // Validate and calculate every requested item
        for (OrderItemRequest itemRequest : request.items()) {

            Long menuItemId = itemRequest.menuItemId();

            Integer quantity = itemRequest.quantity();

            if (quantity > MAX_QUANTITY) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Maximum quantity allowed per item is "
                                + MAX_QUANTITY
                );
            }

            if (!processedMenuItemIds.add(menuItemId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Duplicate menu item IDs are not allowed"
                );
            }

            MenuItem menuItem = menuItemRepository
                    .findById(menuItemId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Menu item not found: " + menuItemId
                    ));

            // Ensure item belongs to the selected restaurant
            if (!menuItem.getRestaurant().getId()
                    .equals(restaurant.getId())) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Menu item does not belong to the selected restaurant"
                );
            }

            // Ensure item is available
            if (!menuItem.isAvailable()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Menu item is currently unavailable: "
                                + menuItem.getName()
                );
            }

            // Calculate subtotal using database price
            BigDecimal unitPrice = menuItem.getPrice();

            BigDecimal itemSubtotal = unitPrice.multiply(
                    BigDecimal.valueOf(quantity)
            );

            subtotal = subtotal.add(itemSubtotal);

            // Create order item
            OrderItem orderItem = new OrderItem();

            orderItem.setMenuItem(menuItem);
            orderItem.setItemName(menuItem.getName());
            orderItem.setUnitPrice(unitPrice);
            orderItem.setQuantity(quantity);
            orderItem.setSubtotal(itemSubtotal);

            orderItems.add(orderItem);
        }

        // Calculate final order amount
        BigDecimal totalAmount = subtotal.add(DELIVERY_FEE);

        // Create customer order
        CustomerOrder order = new CustomerOrder();

        order.setCustomer(customer);
        order.setRestaurant(restaurant);
        order.setDeliveryAddress(
                request.deliveryAddress().trim()
        );
        order.setDeliveryLatitude(request.deliveryLatitude());
        order.setDeliveryLongitude(request.deliveryLongitude());
        order.setSubtotal(subtotal);
        order.setDeliveryFee(DELIVERY_FEE);
        order.setTotalAmount(totalAmount);
        order.setStatus(OrderStatus.PLACED);
        order.setPaymentMethod(request.paymentMethod());
        order.setPaymentStatus(PaymentStatus.PENDING);
        order.setSpecialInstructions(
                request.specialInstructions()
        );

        CustomerOrder savedOrder =
                orderRepository.save(order);

        // Associate items with the saved order
        for (OrderItem orderItem : orderItems) {
            orderItem.setOrder(savedOrder);
        }

        List<OrderItem> savedItems =
                orderItemRepository.saveAll(orderItems);

        return mapToResponse(savedOrder, savedItems);
    }

    // Retrieve all orders placed by the authenticated customer
    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(String customerEmail) {

        AppUser customer = userRepository.findByEmail(customerEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer not found"
                ));

        if (customer.getRole() != Role.CUSTOMER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only customers can access their orders"
            );
        }

        return orderRepository
                .findByCustomerIdOrderByCreatedAtDesc(customer.getId())
                .stream()
                .map(this::mapOrderWithItems)
                .toList();
    }


    // Retrieve a particular order belonging to the authenticated customer
    @Transactional(readOnly = true)
    public OrderResponse getMyOrderById(
            Long orderId,
            String customerEmail
    ) {

        AppUser customer = userRepository.findByEmail(customerEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer not found"
                ));

        if (customer.getRole() != Role.CUSTOMER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only customers can access their orders"
            );
        }

        CustomerOrder order = orderRepository
                .findByIdAndCustomerId(orderId, customer.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                ));

        return mapOrderWithItems(order);
    }


    // Retrieve orders belonging to a restaurant owned by the authenticated owner
    @Transactional(readOnly = true)
    public List<OrderResponse> getRestaurantOrders(
            Long restaurantId,
            String ownerEmail
    ) {

        AppUser owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Restaurant owner not found"
                ));

        if (owner.getRole() != Role.RESTAURANT) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only restaurant owners can access restaurant orders"
            );
        }

        Restaurant restaurant = restaurantRepository
                .findByIdAndOwnerId(restaurantId, owner.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Restaurant not found or you do not own this restaurant"
                ));

        return orderRepository
                .findByRestaurantIdOrderByCreatedAtDesc(restaurant.getId())
                .stream()
                .map(this::mapOrderWithItems)
                .toList();
    }

    // Restaurant owner updates an order's status
    @Transactional
    public OrderResponse updateRestaurantOrderStatus(
            Long orderId,
            OrderStatus newStatus,
            String ownerEmail
    ) {

        AppUser owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Restaurant owner not found"
                ));

        if (owner.getRole() != Role.RESTAURANT) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only restaurant owners can update order status"
            );
        }

        CustomerOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                ));

        if (!order.getRestaurant().getOwner().getId()
                .equals(owner.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Order not found or you do not own its restaurant"
            );
        }

        OrderStatus currentStatus = order.getStatus();

        boolean validTransition =
                (currentStatus == OrderStatus.PLACED &&
                        (newStatus == OrderStatus.CONFIRMED ||
                                newStatus == OrderStatus.REJECTED))

                        || (currentStatus == OrderStatus.CONFIRMED &&
                        newStatus == OrderStatus.PREPARING)

                        || (currentStatus == OrderStatus.PREPARING &&
                        newStatus == OrderStatus.READY_FOR_PICKUP);

        if (!validTransition) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid order status transition from "
                            + currentStatus + " to " + newStatus
            );
        }

        order.setStatus(newStatus);

        CustomerOrder updatedOrder =
                orderRepository.saveAndFlush(order);


// Trigger asynchronous dispatch after transaction commits
        if (newStatus == OrderStatus.READY_FOR_PICKUP) {
            eventPublisher.publishEvent(
                    new DispatchRequestedEvent(updatedOrder.getId())
            );
        }

        return mapOrderWithItems(updatedOrder);
    }

    // Customer tracks their own order and assigned rider
    @Transactional(readOnly = true)
    public OrderTrackingResponse getOrderTracking(
            Long orderId,
            String customerEmail
    ) {

        AppUser customer = userRepository.findByEmail(customerEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer not found"
                ));

        if (customer.getRole() != Role.CUSTOMER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only customers can track orders"
            );
        }

        CustomerOrder order = orderRepository
                .findByIdAndCustomerId(orderId, customer.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                ));

        Rider rider = order.getAssignedRider();

        Long riderId = null;
        String riderName = null;
        BigDecimal latitude = null;
        BigDecimal longitude = null;
        LocalDateTime lastLocationUpdate = null;

        Double distanceKm = null;
        Integer etaMinutes = null;

        if (rider != null) {
            riderId = rider.getId();
            riderName = rider.getUser().getFullName();
            latitude = rider.getCurrentLatitude();
            longitude = rider.getCurrentLongitude();
            lastLocationUpdate = rider.getLastLocationUpdate();

            boolean locationIsFresh =
                    lastLocationUpdate != null &&
                            lastLocationUpdate.isAfter(LocalDateTime.now().minusMinutes(2));

            boolean destinationAvailable =
                    order.getDeliveryLatitude() != null &&
                            order.getDeliveryLongitude() != null;

            if (locationIsFresh &&
                    destinationAvailable &&
                    latitude != null &&
                    longitude != null &&
                    order.getStatus() != OrderStatus.DELIVERED &&
                    order.getStatus() != OrderStatus.CANCELLED &&
                    order.getStatus() != OrderStatus.REJECTED) {

                distanceKm = calculateDistance(
                        latitude,
                        longitude,
                        order.getDeliveryLatitude(),
                        order.getDeliveryLongitude()
                );

                // Assumed average delivery speed: 20 km/h
                double averageSpeedKmh = 20.0;

                etaMinutes = (int) Math.ceil(
                        (distanceKm / averageSpeedKmh) * 60
                );
            }
        }

        String trackingMessage = switch (order.getStatus()) {
            case PLACED -> "Order placed successfully. Waiting for restaurant confirmation.";
            case CONFIRMED -> "Restaurant has confirmed your order.";
            case PREPARING -> "Your food is being prepared.";
            case READY_FOR_PICKUP -> "Your food is ready for pickup.";
            case PICKED_UP -> "Your order is on its way.";
            case DELIVERED -> "Your order has been delivered.";
            case CANCELLED -> "Your order was cancelled.";
            case REJECTED -> "Restaurant rejected your order.";
        };

        return new OrderTrackingResponse(
                order.getId(),
                order.getStatus().name(),
                riderId,
                riderName,
                latitude,
                longitude,
                lastLocationUpdate,
                order.getAssignedAt(),
                order.getDeliveredAt(),
                distanceKm,
                etaMinutes,
                trackingMessage
        );
    }


    // Customer cancels their own order
    @Transactional
    public OrderResponse cancelOrder(
            Long orderId,
            String customerEmail
    ) {

        AppUser customer = userRepository.findByEmail(customerEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer not found"
                ));

        if (customer.getRole() != Role.CUSTOMER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only customers can cancel their orders"
            );
        }

        CustomerOrder order = orderRepository
                .findByIdAndCustomerId(orderId, customer.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                ));

        if (order.getStatus() != OrderStatus.PLACED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only newly placed orders can be cancelled"
            );
        }

        order.setStatus(OrderStatus.CANCELLED);

        CustomerOrder updatedOrder =
                orderRepository.saveAndFlush(order);

        return mapOrderWithItems(updatedOrder);
    }


    // Retrieve order and its associated items
    private OrderResponse mapOrderWithItems(CustomerOrder order) {

        List<OrderItem> items =
                orderItemRepository.findByOrderId(order.getId());

        return mapToResponse(order, items);
    }

    // Convert order entity and its items to response DTO
    private OrderResponse mapToResponse(
            CustomerOrder order,
            List<OrderItem> items
    ) {

        List<OrderItemResponse> itemResponses = items
                .stream()
                .map(item -> new OrderItemResponse(
                        item.getId(),
                        item.getMenuItem().getId(),
                        item.getItemName(),
                        item.getUnitPrice(),
                        item.getQuantity(),
                        item.getSubtotal()
                ))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getCustomer().getId(),
                order.getCustomer().getFullName(),
                order.getRestaurant().getId(),
                order.getRestaurant().getName(),
                order.getDeliveryAddress(),
                itemResponses,
                order.getSubtotal(),
                order.getDeliveryFee(),
                order.getTotalAmount(),
                order.getStatus().name(),
                order.getPaymentMethod().name(),
                order.getPaymentStatus().name(),
                order.getSpecialInstructions(),
                order.getCreatedAt(),
                order.getUpdatedAt(),
                order.getDeliveredAt()
        );
    }

    private double calculateDistance(
            BigDecimal lat1,
            BigDecimal lon1,
            BigDecimal lat2,
            BigDecimal lon2
    ) {
        double earthRadiusKm = 6371.0;

        double latitude1 = Math.toRadians(lat1.doubleValue());
        double latitude2 = Math.toRadians(lat2.doubleValue());

        double latitudeDifference =
                Math.toRadians(lat2.doubleValue() - lat1.doubleValue());

        double longitudeDifference =
                Math.toRadians(lon2.doubleValue() - lon1.doubleValue());

        double a =
                Math.sin(latitudeDifference / 2) * Math.sin(latitudeDifference / 2)
                        + Math.cos(latitude1) * Math.cos(latitude2)
                        * Math.sin(longitudeDifference / 2) * Math.sin(longitudeDifference / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return earthRadiusKm * c;
    }
}