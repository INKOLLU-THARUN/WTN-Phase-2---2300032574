package com.agrimarket.product.repository;

import com.agrimarket.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByFarmerIdOrderByCreatedAtDesc(Long farmerId);

    @Query("""
            SELECT p FROM Product p
            WHERE p.active = true
              AND (:categoryId IS NULL OR p.category.id = :categoryId)
              AND (:state IS NULL OR LOWER(p.originState) = LOWER(:state))
              AND (:grade IS NULL OR LOWER(p.grade) = LOWER(:grade))
              AND (:organicOnly = false OR p.organicClaimed = true)
              AND (:keyword IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(p.variety) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%')))
            ORDER BY p.createdAt DESC
            """)
    List<Product> searchProducts(@Param("keyword") String keyword,
                                 @Param("categoryId") Long categoryId,
                                 @Param("state") String state,
                                 @Param("grade") String grade,
                                 @Param("organicOnly") boolean organicOnly);

    List<Product> findByListingStatusInOrderByUpdatedAtDesc(List<String> statuses);
}
