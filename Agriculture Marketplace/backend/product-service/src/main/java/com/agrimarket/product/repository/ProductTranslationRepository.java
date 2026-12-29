package com.agrimarket.product.repository;

import com.agrimarket.product.entity.ProductTranslation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductTranslationRepository extends JpaRepository<ProductTranslation, Long> {
    List<ProductTranslation> findByProductId(Long productId);
    Optional<ProductTranslation> findByProductIdAndLanguageCode(Long productId, String languageCode);
}
