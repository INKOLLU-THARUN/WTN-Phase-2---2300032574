package com.agrimarket.order.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "customer_orders", indexes = {
        @Index(name = "idx_order_buyer", columnList = "buyerId"),
        @Index(name = "idx_order_farmer", columnList = "farmerId"),
        @Index(name = "idx_order_number", columnList = "orderNumber", unique = true)
})
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class CustomerOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String orderNumber;

    @Column(nullable = false)
    private Long buyerId;

    @Column(nullable = false, length = 120)
    private String buyerName;

    @Column(nullable = false, length = 20)
    private String buyerRole;

    @Column(nullable = false)
    private Long farmerId;

    @Column(nullable = false, length = 120)
    private String farmerName;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal productTotal;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal transportCharge;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal platformCommission;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal farmerProceeds;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal grandTotal;

    @Column(nullable = false, length = 80)
    private String pickupState;

    @Column(nullable = false, length = 80)
    private String pickupCity;

    @Column(nullable = false, length = 80)
    private String deliveryState;

    @Column(nullable = false, length = 80)
    private String deliveryCity;

    @Column(nullable = false, length = 255)
    private String deliveryAddressLine;

    @Column(nullable = false, length = 40)
    private String selectedProviderCode;

    @Column(nullable = false, length = 120)
    private String selectedProviderName;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalWeightKg;

    @Builder.Default
    @Column(nullable = false)
    private boolean coldChainRequired = false;

    @Column(nullable = false, length = 30)
    private String status; // PENDING_PAYMENT, CONFIRMED, IN_TRANSIT, DELIVERED, CANCELLED, PAYMENT_FAILED, REFUNDED, PAYMENT_AMOUNT_MISMATCH

    @Column(length = 60)
    private String trackingNumber;

    @Builder.Default
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<OrderItem> items = new ArrayList<>();

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;
}
