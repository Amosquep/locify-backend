package com.locify.locify_backend.dto;

import com.locify.locify_backend.entity.ParkingLotStatus;

import java.math.BigDecimal;
import java.util.UUID;

public record ParkingLotResponseDTO(
        UUID id,
        String name,
        String description,
        String address,
        String city,
        BigDecimal latitude,
        BigDecimal longitude,
        Integer totalCapacity,
        BigDecimal baseHourPrice,
        ParkingLotStatus status,
        UUID operatorId,
        String operatorName
) {
}