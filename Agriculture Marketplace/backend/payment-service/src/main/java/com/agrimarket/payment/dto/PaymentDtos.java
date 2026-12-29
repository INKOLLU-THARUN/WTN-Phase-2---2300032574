package com.agrimarket.payment.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

public class PaymentDtos {

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class InitiatePaymentRequest {
        @NotNull private Long orderId;
        @NotBlank private String orderNumber;
        @NotNull private Long farmerId;
        @NotBlank private String paymentMethod; // UPI, DEBIT_CARD, CREDIT_CARD, NET_BANKING
        private String gatewayProvider; // RAZORPAY_SANDBOX or CASHFREE_SANDBOX
        private String maskedInstrumentHint;
        @NotNull @DecimalMin("1.00") private BigDecimal totalAmount;
        @NotNull private BigDecimal farmerProceeds;
        @NotNull private BigDecimal transportAmount;
        @NotNull private BigDecimal commissionAmount;
        private String idempotencyKey;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class VerifyPaymentRequest {
        @NotBlank private String gatewayOrderId;
        @NotBlank private String gatewayPaymentId;
        private String gatewaySignature;
        private boolean simulateSuccess = true;
        private String failureReason;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class RefundRequest {
        @NotNull private Long paymentId;
        @NotNull @DecimalMin("1.00") private BigDecimal refundAmount;
        @NotBlank private String reason;
    }
}
