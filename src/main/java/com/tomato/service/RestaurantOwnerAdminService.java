package com.tomato.service;

import com.tomato.dto.OwnerRequestResponseDTO;
import com.tomato.entity.AppUser;
import com.tomato.entity.RestaurantOwnerRequest;
import com.tomato.enums.OwnerRequestStatus;
import com.tomato.enums.Role;
import com.tomato.repository.RestaurantOwnerRequestRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RestaurantOwnerAdminService {

    private final RestaurantOwnerRequestRepository requestRepository;

    public RestaurantOwnerAdminService(
            RestaurantOwnerRequestRepository requestRepository
    ) {
        this.requestRepository = requestRepository;
    }

    @Transactional(readOnly = true)
    public List<OwnerRequestResponseDTO> getPendingRequests() {

        return requestRepository
                .findByStatus(OwnerRequestStatus.PENDING)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public OwnerRequestResponseDTO approveRequest(Long requestId) {

        RestaurantOwnerRequest request = getPendingRequest(requestId);

        AppUser user = request.getUser();

        request.setStatus(OwnerRequestStatus.APPROVED);
        request.setReviewedAt(LocalDateTime.now());

        user.setRole(Role.RESTAURANT);

        return mapToResponse(request);
    }

    @Transactional
    public OwnerRequestResponseDTO rejectRequest(Long requestId) {

        RestaurantOwnerRequest request = getPendingRequest(requestId);

        request.setStatus(OwnerRequestStatus.REJECTED);
        request.setReviewedAt(LocalDateTime.now());

        return mapToResponse(request);
    }

    private RestaurantOwnerRequest getPendingRequest(Long requestId) {

        RestaurantOwnerRequest request =
                requestRepository.findById(requestId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Owner application not found"
                        ));

        if (request.getStatus() != OwnerRequestStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This application has already been reviewed"
            );
        }

        return request;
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