package com.agrimarket.logistics.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "transport_quotations")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class TransportQuotation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String quoteCode;

    @Column(nullable = false, length = 40)
    private String providerCode;

    @Column(nullable = false, length = 120)
    private String providerName;

    @Column(nullable = false, length = 60)
    private String vehicleType;

    @Column(nullable = false, length = 80)
    private String pickupState;

    @Column(nullable = false, length = 80)
    private String deliveryState;

    @Column(nullable = false)
    private int distanceKm;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal weightKg;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal quotedChargeInr;

    @Column(nullable = false)
    private int estimatedDays;

    @Column(length = 160)
    private String quotationLabel;

    @CreationTimestamp
    private Instant createdAt;
}
