package com.agrimarket.pricing.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "product_pricing_rules", indexes = {
        @Index(name = "idx_pricing_product", columnList = "productId", unique = true),
        @Index(name = "idx_pricing_farmer", columnList = "farmerId")
})
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class ProductPricingRule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long productId;

    @Column(nullable = false)
    private Long farmerId;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal productionCostPerUnit;

    @Builder.Default
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal packagingCostPerUnit = BigDecimal.valueOf(2.00);

    @Builder.Default
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal storageCostPerUnit = BigDecimal.valueOf(1.00);

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal customerPrice;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal retailerPrice;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal wholesalerPrice;

    @Builder.Default
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal customerMoq = BigDecimal.ONE;

    @Builder.Default
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal retailerMoq = BigDecimal.valueOf(25);

    @Builder.Default
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal wholesalerMoq = BigDecimal.valueOf(100);

    @Builder.Default
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal bulkDiscountThresholdQty = BigDecimal.valueOf(500);

    @Builder.Default
    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal bulkDiscountPercent = BigDecimal.valueOf(3.00);

    @Builder.Default
    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal platformCommissionPercent = BigDecimal.valueOf(2.50);

    @UpdateTimestamp
    private Instant updatedAt;
}
