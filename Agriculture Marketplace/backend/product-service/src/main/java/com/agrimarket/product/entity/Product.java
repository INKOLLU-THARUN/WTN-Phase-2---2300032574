package com.agrimarket.product.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "products", indexes = {
        @Index(name = "idx_product_farmer", columnList = "farmerId"),
        @Index(name = "idx_product_state", columnList = "originState"),
        @Index(name = "idx_product_status", columnList = "listingStatus")
})
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long farmerId;

    @Column(nullable = false, length = 120)
    private String farmerName;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(nullable = false, length = 100)
    private String variety;

    @Column(nullable = false, length = 60)
    private String grade; // Grade A, Grade B, Export Quality, Farm Fresh

    @Column(nullable = false, length = 30)
    private String unit; // kg, quintal, ton, crate

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal packWeightKg;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(nullable = false, length = 80)
    private String originState;

    @Column(nullable = false, length = 80)
    private String originDistrict;

    @Builder.Default
    private boolean organicClaimed = false;

    @Column(length = 120)
    private String organicCertificationNumber;

    // Farmer-confirmed flag preventing unreviewed AI auto-publish
    @Builder.Default
    private boolean farmerConfirmedDetails = true;

    @Builder.Default
    private boolean active = true;

    @Builder.Default
    @Column(nullable = false, length = 30)
    private String listingStatus = "APPROVED"; // PENDING_REVIEW, APPROVED, CORRECTION_REQUIRED, FLAGGED

    @Column(length = 500)
    private String reviewNotes;

    @Column(length = 500)
    private String primaryImageUrl;

    @Builder.Default
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<ProductImage> images = new ArrayList<>();

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;
}
