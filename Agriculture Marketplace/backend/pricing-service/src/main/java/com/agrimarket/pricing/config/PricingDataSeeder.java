package com.agrimarket.pricing.config;

import com.agrimarket.pricing.entity.MarketPriceRecord;
import com.agrimarket.pricing.entity.PlatformCommissionConfig;
import com.agrimarket.pricing.entity.ProductPricingRule;
import com.agrimarket.pricing.repository.MarketPriceRecordRepository;
import com.agrimarket.pricing.repository.PlatformCommissionConfigRepository;
import com.agrimarket.pricing.repository.ProductPricingRuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class PricingDataSeeder implements CommandLineRunner {

    private final ProductPricingRuleRepository ruleRepository;
    private final MarketPriceRecordRepository marketPriceRepository;
    private final PlatformCommissionConfigRepository commissionConfigRepository;

    @Override
    public void run(String... args) {
        if (commissionConfigRepository.count() == 0) {
            commissionConfigRepository.save(PlatformCommissionConfig.builder()
                    .id(1L).defaultCommissionPercent(BigDecimal.valueOf(2.50))
                    .notes("Default marketplace facilitation commission").build());
        }

        if (ruleRepository.count() == 0) {
            ruleRepository.saveAll(List.of(
                    rule(1L, 2L, 30, 50, 45, 40, 1, 25, 100),
                    rule(2L, 3L, 52, 85, 76, 68, 1, 25, 100),
                    rule(3L, 3L, 22, 38, 34, 30, 5, 50, 200),
                    rule(4L, 2L, 120, 210, 185, 165, 1, 20, 100),
                    rule(5L, 2L, 48, 95, 80, 68, 2, 20, 100),
                    rule(6L, 3L, 82, 138, 124, 112, 1, 25, 100),
                    rule(7L, 2L, 16, 34, 28, 23, 5, 50, 250)
            ));
        }

        if (marketPriceRepository.count() == 0) {
            LocalDate today = LocalDate.now();
            marketPriceRepository.saveAll(List.of(
                    market("Rice (Sona Masoori)", "BPT 5204", "Grade A", "Andhra Pradesh", "Rajahmundry APMC", 38, 42, 46, today),
                    market("Rice (Basmati 1121)", "1121 Steam", "Export Quality", "Punjab", "Ludhiana Grain Market", 64, 72, 79, today),
                    market("Wheat (Sharbati)", "MP-306", "Grade A", "Punjab", "Khanna Mandi", 28, 31, 35, today),
                    market("Dry Red Chilli", "S4 Teja", "Export Quality", "Andhra Pradesh", "Guntur Mirchi Yard", 155, 172, 190, today),
                    market("Mango (Banganapalli)", "Benishan", "Grade A", "Andhra Pradesh", "Vijayawada Fruit Market", 60, 72, 88, today),
                    market("Toor Dal", "Desi Arhar", "Grade A", "Maharashtra", "Latur APMC", 105, 116, 126, today),
                    market("Onion (Red)", "N-53", "Grade A", "Maharashtra", "Lasalgaon APMC", 20, 24, 29, today)
            ));
        }
    }

    private ProductPricingRule rule(long productId, long farmerId, int prodCost,
                                    int custPrice, int retPrice, int wholePrice,
                                    int custMoq, int retMoq, int wholeMoq) {
        return ProductPricingRule.builder()
                .productId(productId).farmerId(farmerId)
                .productionCostPerUnit(BigDecimal.valueOf(prodCost))
                .packagingCostPerUnit(BigDecimal.valueOf(2))
                .storageCostPerUnit(BigDecimal.valueOf(1))
                .customerPrice(BigDecimal.valueOf(custPrice))
                .retailerPrice(BigDecimal.valueOf(retPrice))
                .wholesalerPrice(BigDecimal.valueOf(wholePrice))
                .customerMoq(BigDecimal.valueOf(custMoq))
                .retailerMoq(BigDecimal.valueOf(retMoq))
                .wholesalerMoq(BigDecimal.valueOf(wholeMoq))
                .bulkDiscountThresholdQty(BigDecimal.valueOf(500))
                .bulkDiscountPercent(BigDecimal.valueOf(3.00))
                .platformCommissionPercent(BigDecimal.valueOf(2.50))
                .build();
    }

    private MarketPriceRecord market(String commodity, String variety, String grade, String state,
                                     String marketName, int min, int modal, int max, LocalDate date) {
        return MarketPriceRecord.builder()
                .commodity(commodity).variety(variety).grade(grade).state(state).marketName(marketName)
                .unit("kg").minPrice(BigDecimal.valueOf(min)).modalPrice(BigDecimal.valueOf(modal))
                .maxPrice(BigDecimal.valueOf(max))
                .sourceLabel("AGMARKNET / eNAM Reference Benchmark (Simulated)")
                .priceDate(date).build();
    }
}
