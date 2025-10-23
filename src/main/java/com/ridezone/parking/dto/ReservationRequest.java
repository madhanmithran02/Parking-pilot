package com.ridezone.parking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReservationRequest {
    
    @NotBlank(message = "User ID is required")
    private String userId;
    
    @NotBlank(message = "Area code is required")
    private String areaCode;
    
    @NotNull(message = "Slot number is required")
    private Integer slotNumber;
    
    @NotBlank(message = "Vehicle registration is required")
    private String vehicleReg;
    
    @NotBlank(message = "Vehicle type is required")
    private String vehicleType;
    
    @NotNull(message = "Start time is required")
    private LocalDateTime startAt;
    
    @NotNull(message = "End time is required")
    private LocalDateTime endAt;
}
