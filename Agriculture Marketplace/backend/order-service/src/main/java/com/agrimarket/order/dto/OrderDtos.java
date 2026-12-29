package com.agrimarket.order.dto;

import com.agrimarket.order.entity.CustomerOrder;
import com.agrimarket.order.entity.OrderStatusHistory;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class OrderDtos {

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AddToCartRequest {
        @NotNull private Long productId;
        @NotNull private Long farmerId;
        @NotBlank private String productName;
        @NotBlank private String originState;
        @NotBlank private String unit;
        @NotNull @DecimalMin("0.1") private BigDecimal quantity;
        private String imageUrl;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class OrderItemRequest {
        @NotNull private Long productId;
        @NotNull @DecimalMin("0.1") private BigDecimal quantity;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PlaceOrderRequest {
        @NotEmpty(message = "Order must contain at least one item")
        private List<OrderItemRequest> items;
        @NotBlank private String deliveryState;
        @NotBlank private String deliveryCity;
        @NotBlank private String deliveryAddressLine;
        @NotBlank private String selectedProviderCode;
        private boolean coldChainRequired;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class UpdateOrderStatusRequest {
        @NotBlank(message = "New status is required")
        private String newStatus;
        private String remarks;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class TrackingStageDto {
        private String key;
        private String label;
        private boolean completed;
        private boolean current;
        private Instant timestamp;
        private String message;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class OrderTrackingResponse {
        private CustomerOrder order;
        private List<TrackingStageDto> primaryStages;
        private boolean exceptional;
        private String exceptionalStatus;
        private List<OrderStatusHistory> history;
    }
}
