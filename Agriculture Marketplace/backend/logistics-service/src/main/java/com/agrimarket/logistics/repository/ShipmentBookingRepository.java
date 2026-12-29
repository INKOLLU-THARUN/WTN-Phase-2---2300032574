package com.agrimarket.logistics.repository;

import com.agrimarket.logistics.entity.ShipmentBooking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ShipmentBookingRepository extends JpaRepository<ShipmentBooking, Long> {
    Optional<ShipmentBooking> findByOrderId(Long orderId);
    Optional<ShipmentBooking> findByTrackingNumber(String trackingNumber);
}
