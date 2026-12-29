package com.agrimarket.pricing.service;

import com.agrimarket.common.enums.UserRole;
import com.agrimarket.common.exception.BusinessException;
import com.agrimarket.common.exception.ResourceNotFoundException;
import com.agrimarket.pricing.dto.PricingDtos.*;
import com.agrimarket.pricing.entity.MarketPriceRecord;
import com.agrimarket.pricing.entity.PlatformCommissionConfig;
import com.agrimarket.pricing.entity.ProductPricingRule;
import com.agrimarket.pricing.repository.MarketPriceRecordRepository;
import com.agrimarket.pricing.repository.PlatformCommissionConfigRepository;
import com.agrimarket.pricing.repository.ProductPricingRuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PricingService {

    private final ProductPricingRuleRepository ruleRepository;
    private final MarketPriceRecordRepository marketPriceRepository;
    private final PlatformCommissionConfigRepository commissionConfigRepository;

    public ProductPricingRule getRuleByProductId(Long productId) {
        return ruleRepository.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Pricing rule not found for product: " + productId));
    }

    public List<ProductPricingRule> getFarmerRules(Long farmerId) {
        return ruleRepository.findByFarmerId(farmerId);
    }

    public List<ProductPricingRule> getAllRules() {
        return ruleRepository.findAll();
    }

    @Transactional
    public ProductPricingRule upsertRule(Long farmerId, PricingRuleRequest req) {
        ProductPricingRule rule = ruleRepository.findByProductId(req.getProductId())
                .orElse(ProductPricingRule.builder()
                        .productId(req.getProductId())
                        .farmerId(farmerId)
                        .build());

        if (!rule.getFarmerId().equals(farmerId)) {
            throw new BusinessException("Only the owning farmer can change product prices", HttpStatus.FORBIDDEN, "NOT_OWNER");
        }

        BigDecimal defaultComm = getGlobalCommissionConfig().getDefaultCommissionPercent();
        rule.setProductionCostPerUnit(req.getProductionCostPerUnit());
        rule.setPackagingCostPerUnit(req.getPackagingCostPerUnit());
        rule.setStorageCostPerUnit(req.getStorageCostPerUnit());
        rule.setCustomerPrice(req.getCustomerPrice());
        rule.setRetailerPrice(req.getRetailerPrice());
        rule.setWholesalerPrice(req.getWholesalerPrice());
        rule.setCustomerMoq(req.getCustomerMoq());
        rule.setRetailerMoq(req.getRetailerMoq());
        rule.setWholesalerMoq(req.getWholesalerMoq());
        rule.setBulkDiscountThresholdQty(req.getBulkDiscountThresholdQty());
        rule.setBulkDiscountPercent(req.getBulkDiscountPercent());
        rule.setPlatformCommissionPercent(defaultComm);

        return ruleRepository.save(rule);
    }

    public PriceQuoteResponse calculateQuote(Long productId, UserRole buyerRole, BigDecimal quantity) {
        if (quantity == null || quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Order quantity must be positive");
        }
        ProductPricingRule rule = getRuleByProductId(productId);

        BigDecimal baseUnitPrice;
        BigDecimal moq;
        switch (buyerRole) {
            case WHOLESALER -> {
                baseUnitPrice = rule.getWholesalerPrice();
                moq = rule.getWholesalerMoq();
            }
            case RETAILER -> {
                baseUnitPrice = rule.getRetailerPrice();
                moq = rule.getRetailerMoq();
            }
            default -> {
                baseUnitPrice = rule.getCustomerPrice();
                moq = rule.getCustomerMoq();
            }
        }

        if (quantity.compareTo(moq) < 0) {
            throw new BusinessException(
                    "Minimum order quantity for " + buyerRole + " is " + moq + " units",
                    HttpStatus.BAD_REQUEST, "BELOW_MOQ");
        }

        boolean discountApplied = rule.getBulkDiscountThresholdQty() != null
                && quantity.compareTo(rule.getBulkDiscountThresholdQty()) >= 0
                && rule.getBulkDiscountPercent().compareTo(BigDecimal.ZERO) > 0;

        BigDecimal grossBeforeDiscount = baseUnitPrice.multiply(quantity).setScale(2, RoundingMode.HALF_UP);
        BigDecimal discountAmount = discountApplied
                ? grossBeforeDiscount.multiply(rule.getBulkDiscountPercent())
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        BigDecimal grossTotal = grossBeforeDiscount.subtract(discountAmount);
        BigDecimal effectiveUnitPrice = grossTotal.divide(quantity, 2, RoundingMode.HALF_UP);

        BigDecimal commission = grossTotal.multiply(rule.getPlatformCommissionPercent())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal farmerGrossProceeds = grossTotal.subtract(commission);

        BigDecimal unitCost = rule.getProductionCostPerUnit()
                .add(rule.getPackagingCostPerUnit())
                .add(rule.getStorageCostPerUnit());
        BigDecimal totalCost = unitCost.multiply(quantity).setScale(2, RoundingMode.HALF_UP);
        BigDecimal estimatedProfit = farmerGrossProceeds.subtract(totalCost);

        return PriceQuoteResponse.builder()
                .productId(productId)
                .farmerId(rule.getFarmerId())
                .buyerRole(buyerRole.name())
                .quantity(quantity)
                .appliedMoq(moq)
                .baseUnitPrice(baseUnitPrice)
                .effectiveUnitPrice(effectiveUnitPrice)
                .bulkDiscountApplied(discountApplied)
                .bulkDiscountAmount(discountAmount)
                .grossProductTotal(grossTotal)
                .platformCommissionPercent(rule.getPlatformCommissionPercent())
                .platformCommissionAmount(commission)
                .farmerGrossProceeds(farmerGrossProceeds)
                .farmerTotalCost(totalCost)
                .estimatedFarmerProfit(estimatedProfit)
                .build();
    }

    public List<MarketPriceRecord> getMarketPrices(String commodity, String state) {
        if (commodity != null && !commodity.isBlank()) {
            return marketPriceRepository.findByCommodityContainingIgnoreCase(commodity.trim());
        }
        if (state != null && !state.isBlank()) {
            return marketPriceRepository.findByStateIgnoreCase(state.trim());
        }
        return marketPriceRepository.findAll();
    }

    public PlatformCommissionConfig getGlobalCommissionConfig() {
        return commissionConfigRepository.findById(1L)
                .orElseGet(() -> commissionConfigRepository.save(PlatformCommissionConfig.builder()
                        .id(1L)
                        .defaultCommissionPercent(BigDecimal.valueOf(2.50))
                        .notes("Standard AgriMarket platform service fee")
                        .build()));
    }

    @Transactional
    public PlatformCommissionConfig updateGlobalCommission(CommissionUpdateRequest req) {
        PlatformCommissionConfig cfg = getGlobalCommissionConfig();
        cfg.setDefaultCommissionPercent(req.getDefaultCommissionPercent());
        if (req.getNotes() != null) {
            cfg.setNotes(req.getNotes());
        }
        return commissionConfigRepository.save(cfg);
    }
}
