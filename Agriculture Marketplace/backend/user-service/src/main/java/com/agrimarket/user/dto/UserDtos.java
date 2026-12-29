package com.agrimarket.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

public class UserDtos {

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class UpdateProfileRequest {
        @NotBlank(message = "Full name is required")
        private String fullName;
        @NotBlank(message = "Phone is required")
        private String phone;
        private String preferredLanguage;
        private String profileImageUrl;
        private String gender;
        private String businessType;
        private String preferredContactMethod;
        private String farmName;
        private String district;
        private String state;
        private Double farmAreaAcres;
        private String primaryCrops;
        private String businessName;
        private String gstNumber;
        private String tradeLicenseNumber;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class LanguagePreferenceRequest {
        @NotBlank(message = "Language code is required")
        private String preferredLanguage;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AddressRequest {
        private String locationName;
        @NotBlank private String addressType;
        @NotBlank private String recipientName;
        @NotBlank private String contactPhone;
        @NotBlank private String streetLine;
        private String village;
        private String mandal;
        @NotBlank private String city;
        @NotBlank private String district;
        @NotBlank private String state;
        @NotBlank private String pincode;
        private Double latitude;
        private Double longitude;
        private Double landArea;
        private String landAreaUnit;
        private String ownershipType;
        private String notes;
        private boolean defaultAddress;
        private boolean activeLocation;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class AdminStatusRequest {
        @NotBlank private String accountStatus; // ACTIVE, SUSPENDED, PENDING_VERIFICATION
        private String kycStatus;
    }
}
