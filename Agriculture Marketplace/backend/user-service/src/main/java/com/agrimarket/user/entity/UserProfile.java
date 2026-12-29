package com.agrimarket.user.entity;

import com.agrimarket.common.enums.UserRole;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "user_profiles", indexes = {
        @Index(name = "idx_user_profile_user_id", columnList = "userId", unique = true),
        @Index(name = "idx_user_profile_role", columnList = "role")
})
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class UserProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long userId;

    @Column(nullable = false, length = 150)
    private String email;

    @Column(nullable = false, length = 120)
    private String fullName;

    @Column(nullable = false, length = 20)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserRole role;

    @Builder.Default
    @Column(nullable = false, length = 10)
    private String preferredLanguage = "en";

    @Builder.Default
    @Column(nullable = false, length = 25)
    private String accountStatus = "ACTIVE";

    // Personal details (additive & backward-compatible)
    @Column(length = 500)
    private String profileImageUrl;

    @Column(length = 20)
    private String gender;

    @Column(length = 60)
    private String businessType;

    @Column(length = 30)
    private String preferredContactMethod;

    // Farmer-specific fields
    private String farmName;
    private String district;
    private String state;
    private Double farmAreaAcres;
    private String primaryCrops;
    private String kycStatus;

    // Wholesaler / Retailer fields
    private String businessName;
    private String gstNumber;
    private String tradeLicenseNumber;

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;
}
