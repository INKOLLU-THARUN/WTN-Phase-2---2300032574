package com.agrimarket.logistics.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "shipment_bookings", indexes = {
        @Index(name = "idx_shipment_order", columnList = "orderId", unique = true),
        @Index(name = "idx_shipment_tracking", columnList = "trackingNumber", unique = true)
})
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class ShipmentBooking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long orderId;

    @Column(nullable = false, unique = true, length = 40)
    private String trackingNumber;

    @Column(nullable = false, length = 40)
    private String providerCode;

    @Column(nullable = false, length = 120)
    private String providerName;

    @Column(nullable = false, length = 80)
    private String pickupState;

    @Column(nullable = false, length = 80)
    private String pickupCity;

    @Column(nullable = false, length = 80)
    private String deliveryState;

    @Column(nullable = false, length = 80)
    private String deliveryCity;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal weightKg;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal transportChargeInr;

    @Column(nullable = false, length = 30)
    private String status; // BOOKED, PICKED_UP, IN_TRANSIT, OUT_FOR_DELIVERY, DELIVERED, CANCELLED

    private LocalDate estimatedDeliveryDate;

    @Builder.Default
    @OneToMany(mappedBy = "shipment", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("eventTime DESC")
    private List<DeliveryTrackingEvent> trackingHistory = new ArrayList<>();

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;
}
