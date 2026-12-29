package com.agrimarket.product.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

public class ProductDtos {

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ProductRequest {
        @NotNull(message = "Category is required")
        private Long categoryId;

        @NotBlank(message = "Product name is required")
        private String name;

        @NotBlank(message = "Product variety is required")
        private String variety;

        @NotBlank(message = "Product grade is required")
        private String grade;

        @NotBlank(message = "Unit is required")
        private String unit;

        @NotNull @DecimalMin("0.1")
        private BigDecimal packWeightKg;

        @NotBlank(message = "Product description is required")
        private String description;

        @NotBlank(message = "Origin state is required")
        private String originState;

        @NotBlank(message = "Origin district is required")
        private String originDistrict;

        private boolean organicClaimed;
        private String organicCertificationNumber;

        @NotNull(message = "Farmer must explicitly confirm product details")
        private Boolean farmerConfirmedDetails;

        private String primaryImageUrl;

        // Metadata emitted to Kafka for AI verification & initial price context
        private BigDecimal referenceSellingPrice;
        private BigDecimal initialStockQuantity;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class AdminReviewRequest {
        @NotBlank private String listingStatus; // APPROVED, CORRECTION_REQUIRED, FLAGGED
        private String reviewNotes;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class ManualTranslationRequest {
        @NotBlank private String languageCode;
        @NotBlank private String translatedName;
        @NotBlank private String translatedDescription;
    }
}
