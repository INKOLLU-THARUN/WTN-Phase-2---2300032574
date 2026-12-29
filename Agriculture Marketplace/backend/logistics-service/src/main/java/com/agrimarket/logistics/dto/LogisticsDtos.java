package com.agrimarket.logistics.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

public class LogisticsDtos {

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class QuoteRequest {
        @NotBlank private String pickupState;
        @NotBlank private String deliveryState;
        @NotNull @DecimalMin("1.0") private BigDecimal weightKg;
        private boolean coldChainRequired;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class BookShipmentRequest {
        @NotNull private Long orderId;
        @NotBlank private String providerCode;
        @NotBlank private String pickupState;
        @NotBlank private String pickupCity;
        @NotBlank private String deliveryState;
        @NotBlank private String deliveryCity;
        @NotNull @DecimalMin("1.0") private BigDecimal weightKg;
        private boolean coldChainRequired;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class TrackingUpdateRequest {
        @NotBlank private String status; // PICKED_UP, IN_TRANSIT, OUT_FOR_DELIVERY, DELIVERED, CANCELLED
        @NotBlank private String location;
        @NotBlank private String remarks;
    }
}
