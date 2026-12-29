package com.agrimarket.inventory.repository;

import com.agrimarket.inventory.entity.StockReservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface StockReservationRepository extends JpaRepository<StockReservation, Long> {
    List<StockReservation> findByOrderId(Long orderId);
    List<StockReservation> findByStatusAndExpiresAtBefore(String status, Instant cutoff);
}
