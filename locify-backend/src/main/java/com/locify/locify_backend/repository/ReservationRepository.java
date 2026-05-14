package com.locify.locify_backend.repository;


import com.locify.locify_backend.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.locify.locify_backend.entity.ReservationStatus;
import java.time.LocalDateTime;
import java.util.List;

import java.time.LocalDateTime;
import java.util.UUID;

public interface ReservationRepository extends JpaRepository<Reservation, UUID> {

    @Query(value = """
            SELECT COUNT(*)
            FROM reservations r
            WHERE r.parking_lot_id = :parkingLotId
              AND r.status::text IN ('CONFIRMED', 'IN_USE')
              AND r.start_time < :requestedEndTime
              AND r.end_time > :requestedStartTime
            """, nativeQuery = true)
    long countOccupiedSlots(
            @Param("parkingLotId") UUID parkingLotId,
            @Param("requestedEndTime") LocalDateTime requestedEndTime,
            @Param("requestedStartTime") LocalDateTime requestedStartTime
    );
    List<Reservation> findByStatus(ReservationStatus status);

    List<Reservation> findByStartTimeBetween(
            LocalDateTime startOfDay,
            LocalDateTime endOfDay
    );
}