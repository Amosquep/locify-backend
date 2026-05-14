package com.locify.locify_backend.dto;

import com.locify.locify_backend.entity.VehicleType;

import java.util.UUID;

public record VehicleResponseDTO(
        UUID id,
        String plate,
        String brand,
        String model,
        String color,
        VehicleType vehicleType,
        Boolean isDefault,
        UUID userId,
        String ownerName
) {
}