package com.agrimarket.pricing.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

public class PricingDtos {

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PricingRuleRequest {
        @NotNull private Long productId;
        @NotNull @DecimalMin("0.01") private BigDecimal productionCostPerUnit;
        @Builder.Default private BigDecimal packagingCostPerUnit = BigDecimal.valueOf(2.0);
        @Builder.Default private BigDecimal storageCostPerUnit = BigDecimal.valueOf(1.0);
        @NotNull @DecimalMin("0.01") private BigDecimal customerPrice;
        @NotNull @DecimalMin("0.01") private BigDecimal retailerPrice;
        @NotNull @DecimalMin("0.01") private BigDecimal wholesalerPrice;
        @Builder.Default private BigDecimal customerMoq = BigDecimal.ONE;
        @Builder.Default private BigDecimal retailerMoq = BigDecimal.valueOf(25);
        @Builder.Default private BigDecimal wholesalerMoq = BigDecimal.valueOf(100);
        @Builder.Default private BigDecimal bulkDiscountThresholdQty = BigDecimal.valueOf(500);
        @Builder.Default private BigDecimal bulkDiscountPercent = BigDecimal.valueOf(3.0);
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PriceQuoteResponse {
        private Long productId;
        private Long farmerId;
        private String buyerRole;
        private BigDecimal quantity;
        private BigDecimal appliedMoq;
        private BigDecimal baseUnitPrice;
        private BigDecimal effectiveUnitPrice;
        private boolean bulkDiscountApplied;
        private BigDecimal bulkDiscountAmount;
        private BigDecimal grossProductTotal;
        private BigDecimal platformCommissionPercent;
        private BigDecimal platformCommissionAmount;
        private BigDecimal farmerGrossProceeds;
        private BigDecimal farmerTotalCost;
        private BigDecimal estimatedFarmerProfit;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class CommissionUpdateRequest {
        @NotNull @DecimalMin("0.0")
        private BigDecimal defaultCommissionPercent;
        private String notes;
    }
}
