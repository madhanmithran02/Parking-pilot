package com.ridezone.parking.repository;

import com.ridezone.parking.model.ParkingSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParkingSlotRepository extends JpaRepository<ParkingSlot, Long> {
    List<ParkingSlot> findByAreaCode(String areaCode);
    Optional<ParkingSlot> findByAreaCodeAndSlotNumber(String areaCode, Integer slotNumber);
    Long countByAreaCodeAndStatus(String areaCode, String status);
}
