package com.agrimarket.user.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "user_addresses", indexes = @Index(name = "idx_address_user", columnList = "userId"))
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class UserAddress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(length = 120)
    private String locationName;

    @Column(nullable = false, length = 30)
    private String addressType; // FARM, FARM_PICKUP, RESIDENTIAL, BUSINESS, WAREHOUSE, DELIVERY

    @Column(nullable = false, length = 120)
    private String recipientName;

    @Column(nullable = false, length = 20)
    private String contactPhone;

    @Column(nullable = false, length = 255)
    private String streetLine;

    @Column(length = 100)
    private String village;

    @Column(length = 100)
    private String mandal;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 100)
    private String district;

    @Column(nullable = false, length = 80)
    private String state;

    @Column(nullable = false, length = 10)
    private String pincode;

    private Double latitude;
    private Double longitude;
    private Double landArea;

    @Column(length = 20)
    private String landAreaUnit; // ACRE, HECTARE, GUNTA, SQ_FT

    @Column(length = 30)
    private String ownershipType; // OWNED, LEASED, SHARED, RENTED

    @Column(length = 500)
    private String notes;

    @Builder.Default
    private boolean defaultAddress = false;

    @Builder.Default
    private boolean activeLocation = false;

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;
}
