package com.agrimarket.inventory.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "product_stock", indexes = {
        @Index(name = "idx_stock_product", columnList = "productId", unique = true),
        @Index(name = "idx_stock_farmer", columnList = "farmerId")
})
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class ProductStock {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long productId;

    @Column(nullable = false)
    private Long farmerId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalQuantity;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal availableQuantity;

    @Builder.Default
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal reservedQuantity = BigDecimal.ZERO;

    @Column(nullable = false, length = 30)
    private String unit;

    @Builder.Default
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal lowStockThreshold = BigDecimal.valueOf(50);

    @Version
    private Long version;

    @UpdateTimestamp
    private Instant updatedAt;
}
