package com.agrimarket.logistics.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "delivery_tracking_events")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class DeliveryTrackingEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_id", nullable = false)
    @JsonIgnore
    private ShipmentBooking shipment;

    @Column(nullable = false, length = 30)
    private String status;

    @Column(nullable = false, length = 120)
    private String location;

    @Column(nullable = false, length = 255)
    private String remarks;

    @Column(nullable = false)
    private Instant eventTime;
}
