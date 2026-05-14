package com.locify.locify_backend.service;

import com.locify.locify_backend.dto.CreateParkingLotRequestDTO;
import com.locify.locify_backend.dto.ParkingLotResponseDTO;
import com.locify.locify_backend.dto.UpdateParkingLotRequestDTO;
import com.locify.locify_backend.entity.ParkingLot;
import com.locify.locify_backend.entity.ParkingLotStatus;
import com.locify.locify_backend.entity.ParkingOperator;
import com.locify.locify_backend.repository.ParkingLotRepository;
import com.locify.locify_backend.repository.ParkingOperatorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ParkingLotService {

    private final ParkingLotRepository parkingLotRepository;
    private final ParkingOperatorRepository parkingOperatorRepository;

    public List<ParkingLotResponseDTO> getAllParkingLots() {
        return parkingLotRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    public List<ParkingLotResponseDTO> getActiveParkingLots() {
        return parkingLotRepository.findAll()
                .stream()
                .filter(parkingLot -> parkingLot.getStatus().name().equals("ACTIVE"))
                .map(this::mapToDTO)
                .toList();
    }

    public ParkingLotResponseDTO getParkingLotById(UUID id) {
        ParkingLot parkingLot = parkingLotRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Parqueadero no encontrado"));

        return mapToDTO(parkingLot);
    }

    public ParkingLotResponseDTO createParkingLot(CreateParkingLotRequestDTO request) {
        ParkingOperator operator = parkingOperatorRepository.findById(request.getOperatorId())
                .orElseThrow(() -> new RuntimeException("Operador no encontrado"));

        ParkingLot parkingLot = ParkingLot.builder()
                .operator(operator)
                .name(request.getName())
                .description(request.getDescription())
                .address(request.getAddress())
                .city(request.getCity())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .totalCapacity(request.getTotalCapacity())
                .baseHourPrice(request.getBaseHourPrice())
                .status(ParkingLotStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        ParkingLot savedParkingLot = parkingLotRepository.save(parkingLot);

        return mapToDTO(savedParkingLot);
    }

    public ParkingLotResponseDTO updateParkingLot(UUID id, UpdateParkingLotRequestDTO request) {
        ParkingLot parkingLot = parkingLotRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Parqueadero no encontrado"));

        parkingLot.setName(request.getName());
        parkingLot.setDescription(request.getDescription());
        parkingLot.setAddress(request.getAddress());
        parkingLot.setCity(request.getCity());
        parkingLot.setLatitude(request.getLatitude());
        parkingLot.setLongitude(request.getLongitude());
        parkingLot.setTotalCapacity(request.getTotalCapacity());
        parkingLot.setBaseHourPrice(request.getBaseHourPrice());
        parkingLot.setUpdatedAt(LocalDateTime.now());

        ParkingLot updatedParkingLot = parkingLotRepository.save(parkingLot);

        return mapToDTO(updatedParkingLot);
    }

    public void deleteParkingLot(UUID id) {
        ParkingLot parkingLot = parkingLotRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Parqueadero no encontrado"));

        parkingLot.setStatus(ParkingLotStatus.INACTIVE);
        parkingLot.setUpdatedAt(LocalDateTime.now());

        parkingLotRepository.save(parkingLot);
    }

    private ParkingLotResponseDTO mapToDTO(ParkingLot parkingLot) {
        return new ParkingLotResponseDTO(
                parkingLot.getId(),
                parkingLot.getName(),
                parkingLot.getDescription(),
                parkingLot.getAddress(),
                parkingLot.getCity(),
                parkingLot.getLatitude(),
                parkingLot.getLongitude(),
                parkingLot.getTotalCapacity(),
                parkingLot.getBaseHourPrice(),
                parkingLot.getStatus(),
                parkingLot.getOperator().getId(),
                parkingLot.getOperator().getLegalName()
        );
    }
}