package com.locify.locify_backend.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record AvailabilityResponseDTO(
        UUID parkingLotId,
        String parkingLotName,
        LocalDateTime startTime,
        LocalDateTime endTime,
        Integer totalCapacity,
        Long occupiedSlots,
        Long availableSlots,
        Boolean available
) {
}