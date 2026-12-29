package com.agrimarket.common.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public class MarketplaceEvents {

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class UserRegisteredEvent {
        @Builder.Default private String eventId = UUID.randomUUID().toString();
        @Builder.Default private Instant timestamp = Instant.now();
        private Long userId;
        private String email;
        private String fullName;
        private String phone;
        private String role;
        private String preferredLanguage;
        private String state;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ProductEvent {
        @Builder.Default private String eventId = UUID.randomUUID().toString();
        @Builder.Default private Instant timestamp = Instant.now();
        private Long productId;
        private Long farmerId;
        private String name;
        private String categoryName;
        private String variety;
        private String grade;
        private String unit;
        private String originState;
        private String description;
        private boolean organicClaimed;
        private BigDecimal basePrice;
        private BigDecimal availableQuantity;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class StockEvent {
        @Builder.Default private String eventId = UUID.randomUUID().toString();
        @Builder.Default private Instant timestamp = Instant.now();
        private Long orderId;
        private Long productId;
        private Long farmerId;
        private BigDecimal quantity;
        private BigDecimal remainingAvailable;
        private String status;
        private String reason;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class OrderEvent {
        @Builder.Default private String eventId = UUID.randomUUID().toString();
        @Builder.Default private Instant timestamp = Instant.now();
        private Long orderId;
        private String orderNumber;
        private Long buyerId;
        private String buyerRole;
        private Long farmerId;
        private BigDecimal productTotal;
        private BigDecimal transportCharge;
        private BigDecimal platformCommission;
        private BigDecimal grandTotal;
        private String pickupState;
        private String pickupCity;
        private String deliveryState;
        private String deliveryCity;
        private String selectedProviderCode;
        private BigDecimal totalWeightKg;
        private String status;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class PaymentEvent {
        @Builder.Default private String eventId = UUID.randomUUID().toString();
        @Builder.Default private Instant timestamp = Instant.now();
        private Long paymentId;
        private Long orderId;
        private String orderNumber;
        private Long buyerId;
        private Long farmerId;
        private String gatewayOrderId;
        private String gatewayPaymentId;
        private String paymentMethod;
        private BigDecimal totalAmount;
        private BigDecimal farmerProceeds;
        private BigDecimal transportAmount;
        private BigDecimal commissionAmount;
        private String status;
        private String failureReason;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class LogisticsEvent {
        @Builder.Default private String eventId = UUID.randomUUID().toString();
        @Builder.Default private Instant timestamp = Instant.now();
        private Long shipmentId;
        private Long orderId;
        private String trackingNumber;
        private String providerCode;
        private String providerName;
        private String status;
        private String currentLocation;
        private String remarks;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ListingErrorEvent {
        @Builder.Default private String eventId = UUID.randomUUID().toString();
        @Builder.Default private Instant timestamp = Instant.now();
        private Long reviewId;
        private Long productId;
        private Long farmerId;
        private String productName;
        private String severity;
        private String detectedIssues;
        private String suggestedCorrectionMessage;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class NotificationEvent {
        @Builder.Default private String eventId = UUID.randomUUID().toString();
        @Builder.Default private Instant timestamp = Instant.now();
        private Long recipientUserId;
        private String recipientRole;
        private String templateKey;
        private String channel;
        private String preferredLanguage;
        private Map<String, String> params;
    }
}
