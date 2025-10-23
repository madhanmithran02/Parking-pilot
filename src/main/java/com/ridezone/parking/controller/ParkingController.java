package com.ridezone.parking.controller;

import com.ridezone.parking.dto.ApiResponse;
import com.ridezone.parking.dto.ReservationRequest;
import com.ridezone.parking.model.ParkingArea;
import com.ridezone.parking.model.ParkingSlot;
import com.ridezone.parking.model.Reservation;
import com.ridezone.parking.service.ParkingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/parking")
@RequiredArgsConstructor
public class ParkingController {
    
    private final ParkingService parkingService;
    
    @GetMapping("/areas")
    public ResponseEntity<ApiResponse<List<ParkingArea>>> getAllAreas() {
        List<ParkingArea> areas = parkingService.getAllAreas();
        return ResponseEntity.ok(ApiResponse.success("Areas retrieved successfully", areas));
    }
    
    @GetMapping("/areas/{areaCode}/slots")
    public ResponseEntity<ApiResponse<List<ParkingSlot>>> getSlotsByArea(@PathVariable String areaCode) {
        List<ParkingSlot> slots = parkingService.getSlotsByArea(areaCode);
        return ResponseEntity.ok(ApiResponse.success("Slots retrieved successfully", slots));
    }
    
    @GetMapping("/reservations/{userId}")
    public ResponseEntity<ApiResponse<List<Reservation>>> getUserReservations(@PathVariable String userId) {
        List<Reservation> reservations = parkingService.getUserReservations(userId);
        return ResponseEntity.ok(ApiResponse.success("Reservations retrieved successfully", reservations));
    }
    
    @PostMapping("/reservations")
    public ResponseEntity<ApiResponse<Reservation>> createReservation(@Valid @RequestBody ReservationRequest request) {
        try {
            Reservation reservation = parkingService.createReservation(request);
            return ResponseEntity.ok(ApiResponse.success("Reservation created successfully", reservation));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PostMapping("/reservations/{qrId}/entry")
    public ResponseEntity<ApiResponse<Reservation>> simulateEntry(@PathVariable String qrId) {
        try {
            Reservation reservation = parkingService.simulateEntry(qrId);
            return ResponseEntity.ok(ApiResponse.success("Entry recorded successfully", reservation));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PostMapping("/reservations/{qrId}/exit")
    public ResponseEntity<ApiResponse<Reservation>> simulateExit(@PathVariable String qrId) {
        try {
            Reservation reservation = parkingService.simulateExit(qrId);
            return ResponseEntity.ok(ApiResponse.success("Exit recorded successfully", reservation));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @DeleteMapping("/reservations/{id}")
    public ResponseEntity<ApiResponse<Void>> cancelReservation(@PathVariable Long id) {
        try {
            parkingService.cancelReservation(id);
            return ResponseEntity.ok(ApiResponse.success("Reservation cancelled successfully", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PostMapping("/init")
    public ResponseEntity<ApiResponse<Void>> initializeAreas() {
        parkingService.initializeAreas();
        return ResponseEntity.ok(ApiResponse.success("Areas initialized successfully", null));
    }
}
