package com.ridezone.parking.repository;

import com.ridezone.parking.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByUserId(String userId);
    Optional<Reservation> findByQrId(String qrId);
    
    @Query("SELECT r FROM Reservation r WHERE r.userId = :userId " +
           "AND r.status IN ('reserved', 'active') " +
           "AND ((r.startAt <= :endAt AND r.endAt >= :startAt))")
    List<Reservation> findOverlappingReservations(String userId, LocalDateTime startAt, LocalDateTime endAt);
    
    List<Reservation> findTop10ByOrderByCreatedAtDesc();
}
