package com.agrimarket.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

public class AiDtos {

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ListingAssistRequest {
        private String imageFilename;
        private String farmerNotes;
        private String state;
        private String preferredLanguage;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ListingAssistResponse {
        private String suggestedName;
        private String suggestedCategory;
        private String suggestedVariety;
        private String suggestedDescription;
        private String storageTip;
        private String safetyDisclaimer;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class MarketPriceAnalysisRequest {
        private String commodity;
        private String variety;
        private String grade;
        private String state;
        private String unit;
        private BigDecimal farmerProposedPrice;
        private String preferredLanguage;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class MarketPriceAnalysisResponse {
        private String commodity;
        private String state;
        private String benchmarkSource;
        private BigDecimal marketMinPrice;
        private BigDecimal marketModalPrice;
        private BigDecimal marketMaxPrice;
        private BigDecimal suggestedSellingPrice;
        private String pricingAssessment;
        private String farmerControlNotice;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ListingValidationRequest {
        private Long productId;
        private Long farmerId;
        private String name;
        private String categoryName;
        private String description;
        private String unit;
        private BigDecimal price;
        private BigDecimal quantity;
        private boolean organicClaimed;
        private String organicCertificationNumber;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ListingValidationResponse {
        private String severity;
        private List<String> issues;
        private String suggestedCorrectionMessage;
        private boolean requiresAdminReview;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class SupportChatRequest {
        @NotBlank(message = "Query is required")
        @Size(max = 1000, message = "Query must not exceed 1000 characters")
        private String query;
        private String userRole;
        private String preferredLanguage;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class SupportChatResponse {
        private String reply;
        private String mode;
        private String providerUsed;
        private String advisoryDisclaimer;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class AdminReviewDecisionRequest {
        private String adminStatus; // APPROVED_AND_SENT, DISMISSED
        private String adminNotes;
    }
}
