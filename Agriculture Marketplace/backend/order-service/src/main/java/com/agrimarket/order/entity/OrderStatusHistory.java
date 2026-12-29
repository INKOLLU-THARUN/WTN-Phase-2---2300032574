package com.agrimarket.order.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

/**
 * Immutable append-only audit log of every order status transition.
 */
@Entity
@Table(name = "order_status_history", indexes = {
        @Index(name = "idx_order_history_order", columnList = "orderId,createdAt")
})
@Getter @Builder @NoArgsConstructor @AllArgsConstructor
public class OrderStatusHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long orderId;

    @Column(length = 40)
    private String previousStatus;

    @Column(nullable = false, length = 40)
    private String newStatus;

    private Long updatedByUserId;

    @Column(length = 120)
    private String updatedByName;

    @Column(length = 30)
    private String updatedByRole;

    @Column(nullable = false, length = 20)
    private String updateSource; // AUTOMATIC | MANUAL

    @Column(length = 500)
    private String remarks;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
}
