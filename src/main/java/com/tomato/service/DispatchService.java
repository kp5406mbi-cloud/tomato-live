package com.tomato.service;

import com.tomato.entity.CustomerOrder;
import com.tomato.entity.OrderItem;
import com.tomato.entity.Rider;
import com.tomato.entity.Restaurant;
import com.tomato.enums.OrderStatus;
import com.tomato.enums.RiderStatus;
import com.tomato.repository.CustomerOrderRepository;
import com.tomato.repository.OrderItemRepository;
import com.tomato.repository.RiderRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class DispatchService {

    private final CustomerOrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final RiderRepository riderRepository;

    public DispatchService(
            CustomerOrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            RiderRepository riderRepository
    ) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.riderRepository = riderRepository;
    }

    @Transactional
    public void dispatchOrder(Long orderId) {

        Optional<CustomerOrder> optionalOrder =
                orderRepository.findByIdForUpdate(orderId);

        if (optionalOrder.isEmpty()) {
            System.out.println("Order not found: " + orderId);
            return;
        }

        CustomerOrder order = optionalOrder.get();

        // Idempotency: never assign an already assigned order.
        if (order.getAssignedRider() != null) {
            System.out.println(
                    "Order already assigned: " + orderId
            );
            return;
        }

        if (order.getStatus() != OrderStatus.READY_FOR_PICKUP) {
            System.out.println(
                    "Order is not ready for dispatch: " + orderId
            );
            return;
        }

        Restaurant restaurant = order.getRestaurant();

        if (restaurant.getLatitude() == null
                || restaurant.getLongitude() == null) {

            System.out.println(
                    "Restaurant GPS coordinates missing for order: "
                            + orderId
            );
            return;
        }

        List<OrderItem> items =
                orderItemRepository.findByOrderId(orderId);

        int requiredCapacity = items.stream()
                .mapToInt(OrderItem::getQuantity)
                .sum();

        if (requiredCapacity <= 0) {
            System.out.println(
                    "Invalid order capacity: " + orderId
            );
            return;
        }

        // Consider only available riders.
        List<Rider> availableRiders =
                riderRepository.findByStatus(RiderStatus.AVAILABLE);

        // Filter riders with valid, recent GPS and enough capacity.
        List<Rider> eligibleRiders = availableRiders.stream()
                .filter(rider ->
                        rider.getCurrentLatitude() != null
                                && rider.getCurrentLongitude() != null
                )
                .filter(rider ->
                        rider.getLastLocationUpdate() != null
                                && rider.getLastLocationUpdate()
                                .isAfter(LocalDateTime.now().minusMinutes(2))
                )
                .filter(rider ->
                        rider.getCurrentLoad() + requiredCapacity
                                <= rider.getMaxCapacity()
                )
                .toList();

        if (eligibleRiders.isEmpty()) {
            System.out.println(
                    "No eligible riders available for order: "
                            + orderId
            );
            return;
        }

        // Select the geographically nearest rider.
        Rider nearestRider = eligibleRiders.stream()
                .min(Comparator.comparingDouble(rider ->
                        calculateDistance(
                                restaurant.getLatitude(),
                                restaurant.getLongitude(),
                                rider.getCurrentLatitude(),
                                rider.getCurrentLongitude()
                        )
                ))
                .orElseThrow();

        // Lock the selected rider and recheck capacity.
        Optional<Rider> lockedRider =
                riderRepository.findByIdForUpdate(
                        nearestRider.getId()
                );

        if (lockedRider.isEmpty()) {
            System.out.println("Selected rider no longer exists.");
            return;
        }

        Rider rider = lockedRider.get();

        // Revalidate after acquiring the lock.
        if (rider.getStatus() != RiderStatus.AVAILABLE
                || rider.getCurrentLatitude() == null
                || rider.getCurrentLongitude() == null
                || rider.getLastLocationUpdate() == null
                || rider.getLastLocationUpdate()
                .isBefore(LocalDateTime.now().minusMinutes(2))
                || rider.getCurrentLoad() + requiredCapacity
                > rider.getMaxCapacity()) {

            System.out.println(
                    "Selected rider is no longer eligible. "
                            + "Order: " + orderId
            );
            return;
        }

        // Assign rider.
        rider.setCurrentLoad(
                rider.getCurrentLoad() + requiredCapacity
        );

        if (rider.getCurrentLoad() >= rider.getMaxCapacity()) {
            rider.setStatus(RiderStatus.BUSY);
        }

        order.setAssignedRider(rider);
        order.setAssignedAt(LocalDateTime.now());

        riderRepository.save(rider);
        orderRepository.save(order);

        double distance = calculateDistance(
                restaurant.getLatitude(),
                restaurant.getLongitude(),
                rider.getCurrentLatitude(),
                rider.getCurrentLongitude()
        );

        System.out.println(
                "Order " + orderId
                        + " assigned to rider " + rider.getId()
                        + " | Distance: "
                        + String.format("%.2f km", distance)
                        + " | Rider load: "
                        + rider.getCurrentLoad()
        );
    }

    /**
     * Calculates distance between two GPS coordinates
     * using the Haversine formula.
     */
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
                Math.sin(latitudeDifference / 2)
                        * Math.sin(latitudeDifference / 2)
                        + Math.cos(latitude1)
                        * Math.cos(latitude2)
                        * Math.sin(longitudeDifference / 2)
                        * Math.sin(longitudeDifference / 2);

        double c = 2 * Math.atan2(
                Math.sqrt(a),
                Math.sqrt(1 - a)
        );

        return earthRadiusKm * c;
    }
}