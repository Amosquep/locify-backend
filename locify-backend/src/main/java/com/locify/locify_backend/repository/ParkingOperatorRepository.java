package com.locify.locify_backend.repository;

import com.locify.locify_backend.entity.ParkingOperator;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ParkingOperatorRepository extends JpaRepository<ParkingOperator, UUID> {
}