package com.ridezone.parking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ParkingSystemApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(ParkingSystemApplication.class, args);
        System.out.println("\n🏍️ RideZone Parking System Started Successfully! 🚗");
        System.out.println("API running on http://localhost:8080");
    }
}
