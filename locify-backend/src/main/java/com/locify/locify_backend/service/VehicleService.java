package com.locify.locify_backend.service;

import com.locify.locify_backend.dto.VehicleResponseDTO;
import com.locify.locify_backend.entity.Vehicle;
import com.locify.locify_backend.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VehicleService {

    private final VehicleRepository vehicleRepository;

    public List<VehicleResponseDTO> getAllVehicles() {

        return vehicleRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    private VehicleResponseDTO mapToDTO(Vehicle vehicle) {

        return new VehicleResponseDTO(
                vehicle.getId(),
                vehicle.getPlate(),
                vehicle.getBrand(),
                vehicle.getModel(),
                vehicle.getColor(),
                vehicle.getVehicleType(),
                vehicle.getIsDefault(),
                vehicle.getUser().getId(),
                vehicle.getUser().getFullName()
        );
    }
}