package com.tomato.service;

import com.tomato.dto.CreateRiderRequest;
import com.tomato.dto.RiderResponse;
import com.tomato.entity.AppUser;
import com.tomato.entity.CustomerOrder;
import com.tomato.entity.OrderItem;
import com.tomato.entity.Rider;
import com.tomato.enums.OrderStatus;
import com.tomato.enums.Role;
import com.tomato.enums.RiderStatus;
import com.tomato.repository.CustomerOrderRepository;
import com.tomato.repository.OrderItemRepository;
import com.tomato.repository.RiderRepository;
import com.tomato.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class RiderService {

    private final RiderRepository riderRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CustomerOrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    public RiderService(
            RiderRepository riderRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            CustomerOrderRepository orderRepository,
            OrderItemRepository orderItemRepository
    ) {
        this.riderRepository = riderRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
    }

    private RiderResponse mapToRiderResponse(Rider rider) {

        AppUser user = rider.getUser();

        return new RiderResponse(
                rider.getId(),
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                rider.getStatus(),
                rider.getMaxCapacity(),
                rider.getCurrentLoad()
        );
    }

    @Transactional
    public RiderResponse updateRiderStatus(
            String riderEmail,
            RiderStatus newStatus
    ) {

        Rider rider = riderRepository.findByUser_Email(riderEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Rider profile not found"
                ));

        if (newStatus == RiderStatus.BUSY) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "BUSY status is controlled by the dispatch system"
            );
        }

        if (newStatus == RiderStatus.AVAILABLE) {

            if (rider.getCurrentLatitude() == null ||
                    rider.getCurrentLongitude() == null) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Update your location before becoming available"
                );
            }

            if (rider.getCurrentLoad() >= rider.getMaxCapacity()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Rider has reached maximum capacity"
                );
            }
        }

        rider.setStatus(newStatus);

        rider = riderRepository.save(rider);

        return mapToRiderResponse(rider);
    }

    @Transactional
    public RiderResponse updateRiderLocation(
            String riderEmail,
            BigDecimal latitude,
            BigDecimal longitude
    ) {

        Rider rider = riderRepository.findByUser_Email(riderEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Rider profile not found"
                ));

        rider.setCurrentLatitude(latitude);
        rider.setCurrentLongitude(longitude);
        rider.setLastLocationUpdate(LocalDateTime.now());

        rider = riderRepository.save(rider);

        return mapToRiderResponse(rider);
    }

    @Transactional
    public RiderResponse createRiderAccount(
            CreateRiderRequest request,
            String adminEmail
    ) {

        AppUser admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Admin account not found"
                ));

        if (admin.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only administrators can create rider accounts"
            );
        }

        if (userRepository.existsByEmail(request.email().trim().toLowerCase())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already registered"
            );
        }

        AppUser riderUser = new AppUser();

        riderUser.setFullName(request.fullName());
        riderUser.setEmail(request.email().trim().toLowerCase());
        riderUser.setPassword(passwordEncoder.encode(request.password()));
        riderUser.setRole(Role.RIDER);
        riderUser.setEnabled(true);

        riderUser = userRepository.save(riderUser);

        Rider rider = new Rider();

        rider.setUser(riderUser);
        rider.setStatus(RiderStatus.OFFLINE);
        rider.setMaxCapacity(5);
        rider.setCurrentLoad(0);

        rider = riderRepository.save(rider);

        return new RiderResponse(
                rider.getId(),
                riderUser.getId(),
                riderUser.getFullName(),
                riderUser.getEmail(),
                rider.getStatus(),
                rider.getMaxCapacity(),
                rider.getCurrentLoad()
        );
    }

    @Transactional
    public String pickupOrder(Long orderId, String riderEmail) {

        CustomerOrder order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                ));

        Rider rider = riderRepository.findByUser_Email(riderEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Rider profile not found"
                ));

        Rider lockedRider = riderRepository.findByIdForUpdate(rider.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Rider profile not found"
                ));

        if (order.getAssignedRider() == null ||
                !order.getAssignedRider().getId().equals(lockedRider.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "This order is not assigned to you"
            );
        }

        if (order.getStatus() != OrderStatus.READY_FOR_PICKUP) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Order is not ready for pickup"
            );
        }

        order.setStatus(OrderStatus.PICKED_UP);

        orderRepository.save(order);

        return "Order " + orderId + " picked up successfully";
    }

    @Transactional
    public String deliverOrder(Long orderId, String riderEmail) {

        CustomerOrder order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                ));

        Rider rider = riderRepository.findByUser_Email(riderEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Rider profile not found"
                ));

        Rider lockedRider = riderRepository.findByIdForUpdate(rider.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Rider profile not found"
                ));

        if (order.getAssignedRider() == null ||
                !order.getAssignedRider().getId().equals(lockedRider.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "This order is not assigned to you"
            );
        }

        if (order.getStatus() != OrderStatus.PICKED_UP) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only picked-up orders can be delivered"
            );
        }

        int deliveredCapacity = orderItemRepository.findByOrderId(orderId)
                .stream()
                .mapToInt(OrderItem::getQuantity)
                .sum();

        if (deliveredCapacity <= 0 ||
                lockedRider.getCurrentLoad() < deliveredCapacity) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Invalid rider capacity state"
            );
        }

        lockedRider.setCurrentLoad(
                lockedRider.getCurrentLoad() - deliveredCapacity
        );

        if (lockedRider.getCurrentLoad() < lockedRider.getMaxCapacity()) {
            lockedRider.setStatus(RiderStatus.AVAILABLE);
        }

        order.setStatus(OrderStatus.DELIVERED);
        order.setDeliveredAt(LocalDateTime.now());

        riderRepository.save(lockedRider);
        orderRepository.save(order);

        return "Order " + orderId + " delivered successfully";
    }
}