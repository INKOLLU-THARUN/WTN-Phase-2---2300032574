package com.agrimarket.inventory.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

public class InventoryDtos {

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class StockUpsertRequest {
        @NotNull private Long productId;
        @NotNull @DecimalMin("0.0") private BigDecimal availableQuantity;
        @NotBlank private String unit;
        private BigDecimal lowStockThreshold;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ReserveItem {
        @NotNull private Long productId;
        @NotNull @DecimalMin("0.1") private BigDecimal quantity;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ReserveStockRequest {
        @NotNull private Long orderId;
        @NotNull private List<ReserveItem> items;
    }
}
