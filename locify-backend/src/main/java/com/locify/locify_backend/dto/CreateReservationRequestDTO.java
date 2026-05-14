package com.locify.locify_backend.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public record CreateReservationRequestDTO(

        @NotNull(message = "El usuario es obligatorio")
        UUID userId,

        @NotNull(message = "El vehículo es obligatorio")
        UUID vehicleId,

        @NotNull(message = "El parqueadero es obligatorio")
        UUID parkingLotId,

        @NotNull(message = "La fecha de inicio es obligatoria")
        @Future(message = "La fecha de inicio debe ser futura")
        LocalDateTime startTime,

        @NotNull(message = "La fecha de finalización es obligatoria")
        LocalDateTime endTime

) {
}
