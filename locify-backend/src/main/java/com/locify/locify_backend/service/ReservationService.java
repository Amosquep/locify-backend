package com.locify.locify_backend.service;

import com.locify.locify_backend.dto.AvailabilityResponseDTO;
import com.locify.locify_backend.dto.CreateReservationRequestDTO;
import com.locify.locify_backend.dto.ReservationResponseDTO;
import com.locify.locify_backend.entity.ParkingLot;
import com.locify.locify_backend.entity.Reservation;
import com.locify.locify_backend.entity.ReservationStatus;
import com.locify.locify_backend.entity.User;
import com.locify.locify_backend.entity.Vehicle;
import com.locify.locify_backend.repository.ParkingLotRepository;
import com.locify.locify_backend.repository.ReservationRepository;
import com.locify.locify_backend.repository.UserRepository;
import com.locify.locify_backend.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ParkingLotRepository parkingLotRepository;
    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;

    public List<ReservationResponseDTO> getAllReservations() {
        return reservationRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    public List<ReservationResponseDTO> getInUseReservations() {
        return reservationRepository.findByStatus(ReservationStatus.IN_USE)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    public List<ReservationResponseDTO> getTodayReservations() {
        LocalDateTime startOfDay = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1).minusSeconds(1);

        return reservationRepository.findByStartTimeBetween(startOfDay, endOfDay)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    public ReservationResponseDTO getReservationById(UUID id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada"));

        return mapToDTO(reservation);
    }

    public AvailabilityResponseDTO checkAvailability(
            UUID parkingLotId,
            LocalDateTime startTime,
            LocalDateTime endTime
    ) {
        ParkingLot parkingLot = parkingLotRepository.findById(parkingLotId)
                .orElseThrow(() -> new RuntimeException("Parqueadero no encontrado"));

        long occupiedSlots = reservationRepository.countOccupiedSlots(
                parkingLotId,
                endTime,
                startTime
        );

        long availableSlots = parkingLot.getTotalCapacity() - occupiedSlots;

        return new AvailabilityResponseDTO(
                parkingLot.getId(),
                parkingLot.getName(),
                startTime,
                endTime,
                parkingLot.getTotalCapacity(),
                occupiedSlots,
                availableSlots,
                availableSlots > 0
        );
    }

    public ReservationResponseDTO createReservation(CreateReservationRequestDTO request) {
        if (!request.endTime().isAfter(request.startTime())) {
            throw new RuntimeException("La fecha de finalización debe ser posterior a la fecha de inicio");
        }

        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Vehicle vehicle = vehicleRepository.findById(request.vehicleId())
                .orElseThrow(() -> new RuntimeException("Vehículo no encontrado"));

        ParkingLot parkingLot = parkingLotRepository.findById(request.parkingLotId())
                .orElseThrow(() -> new RuntimeException("Parqueadero no encontrado"));

        AvailabilityResponseDTO availability = checkAvailability(
                request.parkingLotId(),
                request.startTime(),
                request.endTime()
        );

        if (!availability.available()) {
            throw new RuntimeException("No hay disponibilidad para el rango seleccionado");
        }

        long estimatedMinutesLong = Duration.between(
                request.startTime(),
                request.endTime()
        ).toMinutes();

        int estimatedMinutes = Math.toIntExact(estimatedMinutesLong);

        BigDecimal estimatedAmount = calculateEstimatedAmount(
                parkingLot.getBaseHourPrice(),
                estimatedMinutes
        );

        Reservation reservation = Reservation.builder()
                .reservationCode(generateReservationCode())
                .user(user)
                .vehicle(vehicle)
                .parkingLot(parkingLot)
                .startTime(request.startTime())
                .endTime(request.endTime())
                .actualCheckInTime(null)
                .actualCheckOutTime(null)
                .estimatedMinutes(estimatedMinutes)
                .actualMinutes(null)
                .estimatedAmount(estimatedAmount)
                .overtimeAmount(BigDecimal.ZERO)
                .finalAmount(null)
                .status(ReservationStatus.PENDING_PAYMENT)
                .cancellationReason(null)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Reservation savedReservation = reservationRepository.save(reservation);

        return mapToDTO(savedReservation);
    }

    public ReservationResponseDTO cancelReservation(UUID id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada"));

        if (
                reservation.getStatus() == ReservationStatus.CANCELLED ||
                        reservation.getStatus() == ReservationStatus.COMPLETED ||
                        reservation.getStatus() == ReservationStatus.IN_USE
        ) {
            throw new RuntimeException("La reserva no puede ser cancelada en su estado actual");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservation.setCancellationReason("Cancelada por el usuario");
        reservation.setUpdatedAt(LocalDateTime.now());

        Reservation updatedReservation = reservationRepository.save(reservation);

        return mapToDTO(updatedReservation);
    }

    public ReservationResponseDTO checkInReservation(UUID id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada"));

        if (
                reservation.getStatus() != ReservationStatus.CONFIRMED &&
                        reservation.getStatus() != ReservationStatus.PENDING_PAYMENT
        ) {
            throw new RuntimeException("Solo reservas confirmadas pueden hacer check-in");
        }

        reservation.setActualCheckInTime(LocalDateTime.now());
        reservation.setStatus(ReservationStatus.IN_USE);
        reservation.setUpdatedAt(LocalDateTime.now());

        Reservation updatedReservation = reservationRepository.save(reservation);

        return mapToDTO(updatedReservation);
    }

    public ReservationResponseDTO checkOutReservation(UUID id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada"));

        if (reservation.getStatus() != ReservationStatus.IN_USE) {
            throw new RuntimeException("Solo reservas en uso pueden hacer check-out");
        }

        LocalDateTime checkOutTime = LocalDateTime.now();

        long actualMinutesLong = Duration.between(
                reservation.getActualCheckInTime(),
                checkOutTime
        ).toMinutes();

        int actualMinutes = Math.toIntExact(actualMinutesLong);

        BigDecimal finalAmount = calculateEstimatedAmount(
                reservation.getParkingLot().getBaseHourPrice(),
                actualMinutes
        );

        BigDecimal overtimeAmount = BigDecimal.ZERO;

        if (actualMinutes > reservation.getEstimatedMinutes()) {
            int extraMinutes = actualMinutes - reservation.getEstimatedMinutes();

            overtimeAmount = calculateEstimatedAmount(
                    reservation.getParkingLot().getBaseHourPrice(),
                    extraMinutes
            );
        }

        reservation.setActualCheckOutTime(checkOutTime);
        reservation.setActualMinutes(actualMinutes);
        reservation.setOvertimeAmount(overtimeAmount);
        reservation.setFinalAmount(finalAmount);
        reservation.setStatus(ReservationStatus.COMPLETED);
        reservation.setUpdatedAt(LocalDateTime.now());

        Reservation updatedReservation = reservationRepository.save(reservation);

        return mapToDTO(updatedReservation);
    }

    private BigDecimal calculateEstimatedAmount(BigDecimal baseHourPrice, int estimatedMinutes) {
        BigDecimal minutes = BigDecimal.valueOf(estimatedMinutes);
        BigDecimal hours = minutes.divide(BigDecimal.valueOf(60), 2, java.math.RoundingMode.HALF_UP);

        return baseHourPrice.multiply(hours);
    }

    private String generateReservationCode() {
        long nextNumber = reservationRepository.count() + 1;
        return String.format("RES-%06d", nextNumber);
    }

    private ReservationResponseDTO mapToDTO(Reservation reservation) {
        return new ReservationResponseDTO(
                reservation.getId(),
                reservation.getReservationCode(),

                reservation.getUser().getId(),
                reservation.getUser().getFullName(),

                reservation.getVehicle().getId(),
                reservation.getVehicle().getPlate(),

                reservation.getParkingLot().getId(),
                reservation.getParkingLot().getName(),

                reservation.getStartTime(),
                reservation.getEndTime(),

                reservation.getActualCheckInTime(),
                reservation.getActualCheckOutTime(),

                reservation.getEstimatedMinutes(),
                reservation.getActualMinutes(),

                reservation.getEstimatedAmount(),
                reservation.getOvertimeAmount(),
                reservation.getFinalAmount(),

                reservation.getStatus()
        );
    }
}