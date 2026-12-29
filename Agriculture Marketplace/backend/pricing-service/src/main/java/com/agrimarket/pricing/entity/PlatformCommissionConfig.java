package com.agrimarket.pricing.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "platform_commission_config")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class PlatformCommissionConfig {
    @Id
    private Long id;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal defaultCommissionPercent;

    @Column(length = 255)
    private String notes;
}
