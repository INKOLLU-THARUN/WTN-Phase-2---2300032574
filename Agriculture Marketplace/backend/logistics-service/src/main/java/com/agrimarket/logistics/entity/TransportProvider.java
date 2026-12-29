package com.agrimarket.logistics.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "transport_providers")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class TransportProvider {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String providerCode;

    @Column(nullable = false, length = 120)
    private String providerName;

    @Column(nullable = false, length = 60)
    private String vehicleType; // Mini Truck, Heavy Freight Truck, Reefer Cold-Chain Van, RailKisan Cargo

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal baseChargeInr;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal ratePerKmInr;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal ratePerKgInr;

    private boolean coldChainSupported;

    @Column(nullable = false)
    private int averageSpeedKmPerDay;

    @Builder.Default
    private boolean active = true;

    @Column(length = 255)
    private String rateSourceNote;
}
