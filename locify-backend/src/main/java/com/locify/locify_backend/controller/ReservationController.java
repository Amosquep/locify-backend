package com.locify.locify_backend.controller;

import com.locify.locify_backend.dto.AvailabilityResponseDTO;
import com.locify.locify_backend.dto.CreateReservationRequestDTO;
import com.locify.locify_backend.dto.ReservationResponseDTO;
import com.locify.locify_backend.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;



    @GetMapping
    public List<ReservationResponseDTO> getAllReservations() {
        return reservationService.getAllReservations();
    }

    @GetMapping("/check-availability")
    public AvailabilityResponseDTO checkAvailability(
            @RequestParam UUID parkingLotId,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime startTime,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime endTime
    ) {
        return reservationService.checkAvailability(
                parkingLotId,
                startTime,
                endTime
        );
    }

    @PostMapping
    public ReservationResponseDTO createReservation(
            @Valid @RequestBody CreateReservationRequestDTO request
    ) {
        return reservationService.createReservation(request);
    }

    @GetMapping("/{id}")
    public ReservationResponseDTO getReservationById(
            @PathVariable UUID id
    ) {
        return reservationService.getReservationById(id);
    }

    @PutMapping("/{id}/cancel")
    public ReservationResponseDTO cancelReservation(
            @PathVariable UUID id
    ) {
        return reservationService.cancelReservation(id);
    }

    @PutMapping("/{id}/check-in")
    public ReservationResponseDTO checkInReservation(
            @PathVariable UUID id
    ) {
        return reservationService.checkInReservation(id);
    }
    @PutMapping("/{id}/check-out")
    public ReservationResponseDTO checkOutReservation(
            @PathVariable UUID id
    ) {
        return reservationService.checkOutReservation(id);
    }
    @GetMapping("/in-use")
    public List<ReservationResponseDTO> getInUseReservations() {
        return reservationService.getInUseReservations();
    }

    @GetMapping("/today")
    public List<ReservationResponseDTO> getTodayReservations() {
        return reservationService.getTodayReservations();
    }
}