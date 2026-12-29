package com.agrimarket.pricing.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "market_price_records")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class MarketPriceRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String commodity;

    @Column(nullable = false, length = 100)
    private String variety;

    @Column(nullable = false, length = 60)
    private String grade;

    @Column(nullable = false, length = 80)
    private String state;

    @Column(nullable = false, length = 120)
    private String marketName;

    @Column(nullable = false, length = 20)
    private String unit;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal minPrice;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal modalPrice;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal maxPrice;

    @Column(nullable = false, length = 120)
    private String sourceLabel;

    @Column(nullable = false)
    private LocalDate priceDate;
}
