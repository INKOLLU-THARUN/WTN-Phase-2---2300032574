package com.agrimarket.pricing.repository;

import com.agrimarket.pricing.entity.ProductPricingRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductPricingRuleRepository extends JpaRepository<ProductPricingRule, Long> {
    Optional<ProductPricingRule> findByProductId(Long productId);
    List<ProductPricingRule> findByFarmerId(Long farmerId);
}
