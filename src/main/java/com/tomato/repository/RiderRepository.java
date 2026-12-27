package com.tomato.repository;

import com.tomato.entity.Rider;
import com.tomato.enums.RiderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RiderRepository extends JpaRepository<Rider, Long> {

    Optional<Rider> findByUser_Id(Long userId);

    Optional<Rider> findByUser_Email(String email);

    boolean existsByUser_Id(Long userId);

    List<Rider> findByStatus(RiderStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Rider r WHERE r.id = :riderId")
    Optional<Rider> findByIdForUpdate(
            @Param("riderId") Long riderId
    );
}