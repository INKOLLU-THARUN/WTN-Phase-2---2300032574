package com.agrimarket.payment.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payments", indexes = {
        @Index(name = "idx_payment_order", columnList = "orderId"),
        @Index(name = "idx_payment_idemp", columnList = "idempotencyKey", unique = true),
        @Index(name = "idx_payment_gw_order", columnList = "gatewayOrderId", unique = true)
})
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class PaymentTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String idempotencyKey;

    @Column(nullable = false)
    private Long orderId;

    @Column(nullable = false, length = 50)
    private String orderNumber;

    @Column(nullable = false)
    private Long buyerId;

    @Column(nullable = false)
    private Long farmerId;

    @Column(nullable = false, length = 40)
    private String gatewayProvider; // RAZORPAY_SANDBOX, CASHFREE_SANDBOX

    @Column(nullable = false, unique = true, length = 80)
    private String gatewayOrderId;

    @Column(length = 80)
    private String gatewayPaymentId;

    @Column(nullable = false, length = 30)
    private String paymentMethod; // UPI, DEBIT_CARD, CREDIT_CARD, NET_BANKING

    @Column(length = 30)
    private String maskedInstrumentHint; // e.g. UPI: ramesh@okicici or Card ending 4242 (never raw card/CVV!)

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal farmerProceeds;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal transportAmount;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal commissionAmount;

    @Column(nullable = false, length = 30)
    private String status; // INITIATED, SUCCESS, FAILED, REFUNDED

    @Column(nullable = false, length = 30)
    private String reconciliationStatus; // PENDING, RECONCILED, SETTLED

    @Column(length = 255)
    private String failureReason;

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;
}
