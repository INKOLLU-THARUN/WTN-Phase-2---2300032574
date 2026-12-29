package com.agrimarket.pricing.service;

import com.agrimarket.common.enums.UserRole;
import com.agrimarket.common.exception.BusinessException;
import com.agrimarket.pricing.dto.PricingDtos.PriceQuoteResponse;
import com.agrimarket.pricing.entity.ProductPricingRule;
import com.agrimarket.pricing.repository.MarketPriceRecordRepository;
import com.agrimarket.pricing.repository.PlatformCommissionConfigRepository;
import com.agrimarket.pricing.repository.ProductPricingRuleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PricingServiceTest {

    @Mock private ProductPricingRuleRepository ruleRepository;
    @Mock private MarketPriceRecordRepository marketRepository;
    @Mock private PlatformCommissionConfigRepository commissionRepository;

    private PricingService pricingService;

    @BeforeEach
    void setUp() {
        pricingService = new PricingService(ruleRepository, marketRepository, commissionRepository);
    }

    private ProductPricingRule sampleRiceRule() {
        return ProductPricingRule.builder()
                .productId(1L).farmerId(2L)
                .productionCostPerUnit(BigDecimal.valueOf(30))
                .packagingCostPerUnit(BigDecimal.valueOf(2))
                .storageCostPerUnit(BigDecimal.valueOf(1))
                .customerPrice(BigDecimal.valueOf(50))
                .retailerPrice(BigDecimal.valueOf(45))
                .wholesalerPrice(BigDecimal.valueOf(42))
                .customerMoq(BigDecimal.ONE)
                .retailerMoq(BigDecimal.valueOf(25))
                .wholesalerMoq(BigDecimal.valueOf(100))
                .bulkDiscountThresholdQty(BigDecimal.valueOf(500))
                .bulkDiscountPercent(BigDecimal.valueOf(3.00))
                .platformCommissionPercent(BigDecimal.valueOf(2.50))
                .build();
    }

    @Test
    void calculateQuote_shouldApplyRolePricesAndProfitBreakdown() {
        when(ruleRepository.findByProductId(1L)).thenReturn(Optional.of(sampleRiceRule()));

        PriceQuoteResponse customerQuote = pricingService.calculateQuote(1L, UserRole.CUSTOMER, BigDecimal.valueOf(5));
        assertEquals(0, BigDecimal.valueOf(250).compareTo(customerQuote.getGrossProductTotal()));
        assertFalse(customerQuote.isBulkDiscountApplied());

        PriceQuoteResponse wholesalerQuote = pricingService.calculateQuote(1L, UserRole.WHOLESALER, BigDecimal.valueOf(500));
        assertTrue(wholesalerQuote.isBulkDiscountApplied());
        assertTrue(wholesalerQuote.getEstimatedFarmerProfit().compareTo(BigDecimal.ZERO) > 0);
        // Profit must exclude production+packaging+storage cost and commission
        assertTrue(wholesalerQuote.getEstimatedFarmerProfit().compareTo(wholesalerQuote.getGrossProductTotal()) < 0);
    }

    @Test
    void calculateQuote_shouldEnforceMoq() {
        when(ruleRepository.findByProductId(1L)).thenReturn(Optional.of(sampleRiceRule()));
        BusinessException ex = assertThrows(BusinessException.class,
                () -> pricingService.calculateQuote(1L, UserRole.WHOLESALER, BigDecimal.valueOf(10)));
        assertEquals("BELOW_MOQ", ex.getErrorCode());
    }
}
