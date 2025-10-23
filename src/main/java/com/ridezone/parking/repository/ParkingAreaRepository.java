package com.ridezone.parking.repository;

import com.ridezone.parking.model.ParkingArea;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParkingAreaRepository extends JpaRepository<ParkingArea, Long> {
    Optional<ParkingArea> findByAreaCode(String areaCode);
    List<ParkingArea> findByActiveTrue();
}
