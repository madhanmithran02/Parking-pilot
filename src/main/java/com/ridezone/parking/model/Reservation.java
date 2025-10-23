package com.ridezone.parking.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Reservation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String userId;
    
    @Column(nullable = false)
    private String areaCode;
    
    @Column(nullable = false)
    private Integer slotNumber;
    
    @Column(nullable = false)
    private String vehicleReg;
    
    @Column(nullable = false)
    private String vehicleType; // car, bike, suv, scooter
    
    @Column(nullable = false)
    private LocalDateTime startAt;
    
    @Column(nullable = false)
    private LocalDateTime endAt;
    
    @Column(unique = true, nullable = false)
    private String qrId;
    
    @Column(nullable = false)
    private String status; // reserved, active, completed, cancelled
    
    @Column
    private LocalDateTime enteredAt;
    
    @Column
    private LocalDateTime exitedAt;
    
    @Column
    private Double fineAmount = 0.0;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
