package com.agrimarket.ai.config;

import com.agrimarket.ai.entity.AIListingReview;
import com.agrimarket.ai.repository.AIListingReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AiDataSeeder implements CommandLineRunner {

    private final AIListingReviewRepository reviewRepository;

    @Override
    public void run(String... args) {
        if (reviewRepository.count() > 0) return;

        reviewRepository.save(AIListingReview.builder()
                .productId(4L)
                .farmerId(2L)
                .productName("Guntur Sannam Red Chilli")
                .severity("LOW")
                .detectedIssues("Moisture percentage and harvest month recommended in description for export buyers.")
                .suggestedCorrectionMessage("Dear Farmer Ramesh, adding harvest month and moisture % to 'Guntur Sannam Red Chilli' can improve wholesale buyer confidence.")
                .adminStatus("PENDING_ADMIN_REVIEW")
                .build());
    }
}
