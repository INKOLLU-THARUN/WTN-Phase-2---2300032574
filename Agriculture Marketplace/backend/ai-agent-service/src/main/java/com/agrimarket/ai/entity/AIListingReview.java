package com.agrimarket.ai.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "ai_listing_reviews", indexes = {
        @Index(name = "idx_ai_review_product", columnList = "productId"),
        @Index(name = "idx_ai_review_status", columnList = "adminStatus")
})
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class AIListingReview {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long productId;

    @Column(nullable = false)
    private Long farmerId;

    @Column(nullable = false, length = 160)
    private String productName;

    @Column(nullable = false, length = 20)
    private String severity; // OK, LOW, MEDIUM, HIGH

    @Column(nullable = false, length = 1000)
    private String detectedIssues;

    @Column(nullable = false, length = 1000)
    private String suggestedCorrectionMessage;

    @Builder.Default
    @Column(nullable = false, length = 30)
    private String adminStatus = "PENDING_ADMIN_REVIEW"; // PENDING_ADMIN_REVIEW, APPROVED_AND_SENT, DISMISSED

    private String adminNotes;

    @CreationTimestamp
    private Instant createdAt;
}
