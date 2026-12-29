package com.agrimarket.ai.repository;

import com.agrimarket.ai.entity.AIListingReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AIListingReviewRepository extends JpaRepository<AIListingReview, Long> {
    List<AIListingReview> findByAdminStatusOrderByCreatedAtDesc(String adminStatus);
    List<AIListingReview> findAllByOrderByCreatedAtDesc();
}
