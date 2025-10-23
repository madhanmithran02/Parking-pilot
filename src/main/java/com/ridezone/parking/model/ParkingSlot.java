package com.ridezone.parking.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "parking_slots")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParkingSlot {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String areaCode;
    
    @Column(nullable = false)
    private Integer slotNumber;
    
    @Column(nullable = false)
    private String status; // available, reserved, occupied
    
    @Column
    private Long currentReservationId;
}
