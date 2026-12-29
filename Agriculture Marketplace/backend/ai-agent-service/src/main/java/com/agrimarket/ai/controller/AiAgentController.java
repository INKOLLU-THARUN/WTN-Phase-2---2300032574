package com.agrimarket.ai.controller;

import com.agrimarket.ai.dto.AiDtos.*;
import com.agrimarket.ai.entity.AIListingReview;
import com.agrimarket.ai.service.AiAgentService;
import com.agrimarket.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
@Tag(name = "AI Agent", description = "Product listing suggestions, market price analysis, listing error detection, and support")
public class AiAgentController {

    private final AiAgentService aiAgentService;

    @PostMapping("/assist/listing")
    @PreAuthorize("hasAnyRole('FARMER', 'ADMIN')")
    public ApiResponse<ListingAssistResponse> assistListing(@RequestBody ListingAssistRequest request) {
        return ApiResponse.ok(aiAgentService.suggestListingDetails(request));
    }

    @PostMapping("/analyze/market-price")
    @PreAuthorize("hasAnyRole('FARMER', 'ADMIN')")
    public ApiResponse<MarketPriceAnalysisResponse> analyzeMarketPrice(@RequestBody MarketPriceAnalysisRequest request) {
        return ApiResponse.ok(aiAgentService.analyzeMarketPrice(request));
    }

    @PostMapping("/validate-listing")
    public ApiResponse<ListingValidationResponse> validateListing(@RequestBody ListingValidationRequest request) {
        return ApiResponse.ok(aiAgentService.validateListing(request));
    }

    @GetMapping("/admin/reviews")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<AIListingReview>> getAdminReviews() {
        return ApiResponse.ok(aiAgentService.getAllReviews());
    }

    @PatchMapping("/admin/reviews/{reviewId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<AIListingReview> decideReview(
            @PathVariable Long reviewId,
            @RequestBody AdminReviewDecisionRequest request) {
        return ApiResponse.ok("Admin review decision saved", aiAgentService.decideReview(reviewId, request));
    }

    @PostMapping("/support/chat")
    public ApiResponse<SupportChatResponse> supportChat(@Valid @RequestBody SupportChatRequest request) {
        return ApiResponse.ok(aiAgentService.customerSupport(request));
    }
}
