package com.locify.locify_backend.controller;

import com.locify.locify_backend.dto.CreateParkingLotRequestDTO;
import com.locify.locify_backend.dto.ParkingLotResponseDTO;
import com.locify.locify_backend.dto.UpdateParkingLotRequestDTO;
import com.locify.locify_backend.service.ParkingLotService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/parking-lots")
@RequiredArgsConstructor
public class ParkingLotController {

    private final ParkingLotService parkingLotService;

    @GetMapping
    public List<ParkingLotResponseDTO> getAllParkingLots() {
        return parkingLotService.getAllParkingLots();
    }

    @GetMapping("/active")
    public List<ParkingLotResponseDTO> getActiveParkingLots() {
        return parkingLotService.getActiveParkingLots();
    }

    @GetMapping("/{id}")
    public ParkingLotResponseDTO getParkingLotById(
            @PathVariable UUID id
    ) {
        return parkingLotService.getParkingLotById(id);
    }

    @PostMapping
    public ParkingLotResponseDTO createParkingLot(
            @Valid @RequestBody CreateParkingLotRequestDTO request
    ) {
        return parkingLotService.createParkingLot(request);
    }

    @PutMapping("/{id}")
    public ParkingLotResponseDTO updateParkingLot(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateParkingLotRequestDTO request
    ) {
        return parkingLotService.updateParkingLot(id, request);
    }

    @DeleteMapping("/{id}")
    public void deleteParkingLot(
            @PathVariable UUID id
    ) {
        parkingLotService.deleteParkingLot(id);
    }
}