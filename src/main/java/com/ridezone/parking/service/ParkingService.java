package com.ridezone.parking.service;

import com.ridezone.parking.dto.ReservationRequest;
import com.ridezone.parking.model.ParkingArea;
import com.ridezone.parking.model.ParkingSlot;
import com.ridezone.parking.model.Reservation;
import com.ridezone.parking.repository.ParkingAreaRepository;
import com.ridezone.parking.repository.ParkingSlotRepository;
import com.ridezone.parking.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ParkingService {
    
    private final ParkingAreaRepository parkingAreaRepository;
    private final ParkingSlotRepository parkingSlotRepository;
    private final ReservationRepository reservationRepository;
    
    private static final int GRACE_MINUTES = 10;
    private static final double FINE_PER_HOUR = 50.0;
    
    public List<ParkingArea> getAllAreas() {
        return parkingAreaRepository.findByActiveTrue();
    }
    
    public List<ParkingSlot> getSlotsByArea(String areaCode) {
        return parkingSlotRepository.findByAreaCode(areaCode);
    }
    
    public List<Reservation> getUserReservations(String userId) {
        return reservationRepository.findByUserId(userId);
    }
    
    @Transactional
    public Reservation createReservation(ReservationRequest request) {
        // Validate time
        if (request.getEndAt().isBefore(request.getStartAt())) {
            throw new RuntimeException("End time must be after start time");
        }
        
        // Check for overlapping reservations
        List<Reservation> overlapping = reservationRepository.findOverlappingReservations(
            request.getUserId(), request.getStartAt(), request.getEndAt()
        );
        if (!overlapping.isEmpty()) {
            throw new RuntimeException("You have an overlapping reservation");
        }
        
        // Check if slot is available
        ParkingSlot slot = parkingSlotRepository.findByAreaCodeAndSlotNumber(
            request.getAreaCode(), request.getSlotNumber()
        ).orElseThrow(() -> new RuntimeException("Slot not found"));
        
        if (!"available".equals(slot.getStatus())) {
            throw new RuntimeException("Slot is not available");
        }
        
        // Create reservation
        Reservation reservation = new Reservation();
        reservation.setUserId(request.getUserId());
        reservation.setAreaCode(request.getAreaCode());
        reservation.setSlotNumber(request.getSlotNumber());
        reservation.setVehicleReg(request.getVehicleReg());
        reservation.setVehicleType(request.getVehicleType());
        reservation.setStartAt(request.getStartAt());
        reservation.setEndAt(request.getEndAt());
        reservation.setQrId(UUID.randomUUID().toString());
        reservation.setStatus("reserved");
        
        Reservation saved = reservationRepository.save(reservation);
        
        // Update slot status
        slot.setStatus("reserved");
        slot.setCurrentReservationId(saved.getId());
        parkingSlotRepository.save(slot);
        
        // Update available slots count
        updateAreaAvailability(request.getAreaCode());
        
        return saved;
    }
    
    @Transactional
    public Reservation simulateEntry(String qrId) {
        Reservation reservation = reservationRepository.findByQrId(qrId)
            .orElseThrow(() -> new RuntimeException("Reservation not found"));
        
        if ("active".equals(reservation.getStatus())) {
            throw new RuntimeException("Already entered");
        }
        
        reservation.setStatus("active");
        reservation.setEnteredAt(LocalDateTime.now());
        
        // Update slot to occupied
        ParkingSlot slot = parkingSlotRepository.findByAreaCodeAndSlotNumber(
            reservation.getAreaCode(), reservation.getSlotNumber()
        ).orElseThrow(() -> new RuntimeException("Slot not found"));
        
        slot.setStatus("occupied");
        parkingSlotRepository.save(slot);
        
        return reservationRepository.save(reservation);
    }
    
    @Transactional
    public Reservation simulateExit(String qrId) {
        Reservation reservation = reservationRepository.findByQrId(qrId)
            .orElseThrow(() -> new RuntimeException("Reservation not found"));
        
        if (!"active".equals(reservation.getStatus())) {
            throw new RuntimeException("Reservation not active");
        }
        
        LocalDateTime exitTime = LocalDateTime.now();
        reservation.setExitedAt(exitTime);
        reservation.setStatus("completed");
        
        // Calculate fine
        LocalDateTime graceEnd = reservation.getEndAt().plusMinutes(GRACE_MINUTES);
        if (exitTime.isAfter(graceEnd)) {
            long hoursLate = ChronoUnit.HOURS.between(graceEnd, exitTime) + 1;
            reservation.setFineAmount(hoursLate * FINE_PER_HOUR);
        }
        
        // Free the slot
        ParkingSlot slot = parkingSlotRepository.findByAreaCodeAndSlotNumber(
            reservation.getAreaCode(), reservation.getSlotNumber()
        ).orElseThrow(() -> new RuntimeException("Slot not found"));
        
        slot.setStatus("available");
        slot.setCurrentReservationId(null);
        parkingSlotRepository.save(slot);
        
        // Update available slots count
        updateAreaAvailability(reservation.getAreaCode());
        
        return reservationRepository.save(reservation);
    }
    
    @Transactional
    public void cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
            .orElseThrow(() -> new RuntimeException("Reservation not found"));
        
        if (!"reserved".equals(reservation.getStatus())) {
            throw new RuntimeException("Can only cancel reserved bookings");
        }
        
        reservation.setStatus("cancelled");
        reservationRepository.save(reservation);
        
        // Free the slot
        ParkingSlot slot = parkingSlotRepository.findByAreaCodeAndSlotNumber(
            reservation.getAreaCode(), reservation.getSlotNumber()
        ).orElseThrow(() -> new RuntimeException("Slot not found"));
        
        slot.setStatus("available");
        slot.setCurrentReservationId(null);
        parkingSlotRepository.save(slot);
        
        // Update available slots count
        updateAreaAvailability(reservation.getAreaCode());
    }
    
    private void updateAreaAvailability(String areaCode) {
        ParkingArea area = parkingAreaRepository.findByAreaCode(areaCode)
            .orElseThrow(() -> new RuntimeException("Area not found"));
        
        Long availableCount = parkingSlotRepository.countByAreaCodeAndStatus(areaCode, "available");
        area.setAvailableSlots(availableCount.intValue());
        parkingAreaRepository.save(area);
    }
    
    @Transactional
    public void initializeAreas() {
        if (parkingAreaRepository.count() == 0) {
            // Create areas
            ParkingArea carZone = new ParkingArea(null, "A", "🚗 Car Zone Alpha", 80, "car", 80, true);
            ParkingArea bikeZone = new ParkingArea(null, "B", "🏍️ Bike Zone Beta", 70, "bike", 70, true);
            ParkingArea mixedZone = new ParkingArea(null, "C", "🚙 Mixed Zone Gamma", 50, "mixed", 50, true);
            
            parkingAreaRepository.saveAll(List.of(carZone, bikeZone, mixedZone));
            
            // Create slots for each area
            for (int i = 1; i <= 80; i++) {
                parkingSlotRepository.save(new ParkingSlot(null, "A", i, "available", null));
            }
            for (int i = 1; i <= 70; i++) {
                parkingSlotRepository.save(new ParkingSlot(null, "B", i, "available", null));
            }
            for (int i = 1; i <= 50; i++) {
                parkingSlotRepository.save(new ParkingSlot(null, "C", i, "available", null));
            }
        }
    }
}
