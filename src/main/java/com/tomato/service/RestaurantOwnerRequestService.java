package com.tomato.service;

import com.tomato.dto.OwnerRequestCreateDTO;
import com.tomato.dto.OwnerRequestResponseDTO;
import com.tomato.entity.AppUser;
import com.tomato.entity.RestaurantOwnerRequest;
import com.tomato.enums.OwnerRequestStatus;
import com.tomato.enums.Role;
import com.tomato.repository.RestaurantOwnerRequestRepository;
import com.tomato.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class RestaurantOwnerRequestService {

    private final RestaurantOwnerRequestRepository requestRepository;
    private final UserRepository userRepository;

    public RestaurantOwnerRequestService(
            RestaurantOwnerRequestRepository requestRepository,
            UserRepository userRepository
    ) {
        this.requestRepository = requestRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public OwnerRequestResponseDTO submitRequest(
            OwnerRequestCreateDTO request,
            String userEmail
    ) {
        AppUser user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        if (user.getRole() != Role.CUSTOMER) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only customers can apply for restaurant-owner access"
            );
        }

        if (requestRepository.existsByUserIdAndStatus(
                user.getId(),
                OwnerRequestStatus.PENDING
        )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You already have a pending owner application"
            );
        }

        RestaurantOwnerRequest ownerRequest =
                new RestaurantOwnerRequest();

        ownerRequest.setUser(user);
        ownerRequest.setBusinessName(request.businessName().trim());
        ownerRequest.setBusinessAddress(
                request.businessAddress().trim()
        );
        ownerRequest.setCity(request.city().trim());
        ownerRequest.setContactNumber(
                request.contactNumber().trim()
        );
        ownerRequest.setStatus(OwnerRequestStatus.PENDING);

        RestaurantOwnerRequest savedRequest =
                requestRepository.save(ownerRequest);

        return mapToResponse(savedRequest);
    }

    @Transactional(readOnly = true)
    public List<OwnerRequestResponseDTO> getMyRequests(
            String userEmail
    ) {
        AppUser user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        return requestRepository.findByUserId(user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private OwnerRequestResponseDTO mapToResponse(
            RestaurantOwnerRequest request
    ) {
        AppUser user = request.getUser();

        return new OwnerRequestResponseDTO(
                request.getId(),
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                request.getBusinessName(),
                request.getBusinessAddress(),
                request.getCity(),
                request.getContactNumber(),
                request.getStatus().name(),
                request.getCreatedAt(),
                request.getReviewedAt()
        );
    }
}