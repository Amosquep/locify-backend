package com.locify.locify_backend.dto;

import com.locify.locify_backend.entity.ReservationStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ReservationResponseDTO(

        UUID id,
        String reservationCode,

        UUID userId,
        String userName,

        UUID vehicleId,
        String vehiclePlate,

        UUID parkingLotId,
        String parkingLotName,

        LocalDateTime startTime,
        LocalDateTime endTime,

        LocalDateTime actualCheckInTime,
        LocalDateTime actualCheckOutTime,

        Integer estimatedMinutes,
        Integer actualMinutes,

        BigDecimal estimatedAmount,
        BigDecimal overtimeAmount,
        BigDecimal finalAmount,

        ReservationStatus status

) {
}