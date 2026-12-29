package com.agrimarket.pricing.controller;

import com.agrimarket.common.dto.ApiResponse;
import com.agrimarket.common.enums.UserRole;
import com.agrimarket.common.security.AuthenticatedUser;
import com.agrimarket.pricing.dto.PricingDtos.*;
import com.agrimarket.pricing.entity.MarketPriceRecord;
import com.agrimarket.pricing.entity.PlatformCommissionConfig;
import com.agrimarket.pricing.entity.ProductPricingRule;
import com.agrimarket.pricing.service.PricingService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/pricing")
@RequiredArgsConstructor
@Tag(name = "Pricing", description = "Multi-tier buyer pricing, MOQ, bulk discounts, profit estimation, and market benchmarks")
public class PricingController {

    private final PricingService pricingService;

    @GetMapping("/product/{productId}")
    public ApiResponse<ProductPricingRule> getProductPricing(@PathVariable Long productId) {
        return ApiResponse.ok(pricingService.getRuleByProductId(productId));
    }

    @GetMapping("/public/all")
    public ApiResponse<List<ProductPricingRule>> getAllPricingRules() {
        return ApiResponse.ok(pricingService.getAllRules());
    }

    @GetMapping("/quote")
    public ApiResponse<PriceQuoteResponse> quotePrice(
            @RequestParam Long productId,
            @RequestParam(defaultValue = "CUSTOMER") UserRole buyerRole,
            @RequestParam BigDecimal quantity) {
        return ApiResponse.ok(pricingService.calculateQuote(productId, buyerRole, quantity));
    }

    @GetMapping("/farmer/my-rules")
    @PreAuthorize("hasRole('FARMER')")
    public ApiResponse<List<ProductPricingRule>> myPricingRules(@AuthenticationPrincipal AuthenticatedUser user) {
        return ApiResponse.ok(pricingService.getFarmerRules(user.getUserId()));
    }

    @PutMapping("/farmer/rule")
    @PreAuthorize("hasRole('FARMER')")
    public ApiResponse<ProductPricingRule> upsertRule(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody PricingRuleRequest request) {
        return ApiResponse.ok("Farmer pricing rule saved", pricingService.upsertRule(user.getUserId(), request));
    }

    @GetMapping("/market-rates")
    public ApiResponse<List<MarketPriceRecord>> getMarketRates(
            @RequestParam(required = false) String commodity,
            @RequestParam(required = false) String state) {
        return ApiResponse.ok(pricingService.getMarketPrices(commodity, state));
    }

    @GetMapping("/admin/commission")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<PlatformCommissionConfig> getCommission() {
        return ApiResponse.ok(pricingService.getGlobalCommissionConfig());
    }

    @PutMapping("/admin/commission")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<PlatformCommissionConfig> updateCommission(@Valid @RequestBody CommissionUpdateRequest request) {
        return ApiResponse.ok("Platform commission updated", pricingService.updateGlobalCommission(request));
    }
}
