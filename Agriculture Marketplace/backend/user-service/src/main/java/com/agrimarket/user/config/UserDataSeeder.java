package com.agrimarket.user.config;

import com.agrimarket.common.enums.UserRole;
import com.agrimarket.user.entity.UserAddress;
import com.agrimarket.user.entity.UserProfile;
import com.agrimarket.user.repository.UserAddressRepository;
import com.agrimarket.user.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserDataSeeder implements CommandLineRunner {

    private final UserProfileRepository profileRepository;
    private final UserAddressRepository addressRepository;

    @Override
    public void run(String... args) {
        if (profileRepository.count() > 0) return;

        profileRepository.save(UserProfile.builder()
                .userId(1L).email("admin@agrimarket.in").fullName("Platform Administrator")
                .phone("9000000001").role(UserRole.ADMIN).preferredLanguage("en").state("Telangana").kycStatus("VERIFIED").build());

        profileRepository.save(UserProfile.builder()
                .userId(2L).email("ramesh.farmer@agrimarket.in").fullName("Ramesh Reddy")
                .phone("9848011223").role(UserRole.FARMER).preferredLanguage("te")
                .farmName("Godavari Green Farms").district("East Godavari").state("Andhra Pradesh")
                .farmAreaAcres(14.5).primaryCrops("Sona Masoori Rice, Turmeric, Mango").kycStatus("VERIFIED").build());

        profileRepository.save(UserProfile.builder()
                .userId(3L).email("lakshmi.farmer@agrimarket.in").fullName("Lakshmi Devi")
                .phone("9876543210").role(UserRole.FARMER).preferredLanguage("pa")
                .farmName("Satluj Organic Harvest").district("Ludhiana").state("Punjab")
                .farmAreaAcres(22.0).primaryCrops("Basmati Rice, Sharbati Wheat, Mustard").kycStatus("VERIFIED").build());

        profileRepository.save(UserProfile.builder()
                .userId(4L).email("vikram.wholesale@agrimarket.in").fullName("Vikram Agro Traders")
                .phone("9820098200").role(UserRole.WHOLESALER).preferredLanguage("mr")
                .businessName("Vikram Agro Wholesale Pvt Ltd").gstNumber("27AABCV1234F1Z5")
                .district("Mumbai").state("Maharashtra").kycStatus("VERIFIED").build());

        profileRepository.save(UserProfile.builder()
                .userId(5L).email("anita.retail@agrimarket.in").fullName("Anita Fresh Mart")
                .phone("9811122334").role(UserRole.RETAILER).preferredLanguage("hi")
                .businessName("Anita Organic Retail").gstNumber("07AABCA5678G1Z2")
                .district("New Delhi").state("Delhi").kycStatus("VERIFIED").build());

        profileRepository.save(UserProfile.builder()
                .userId(6L).email("priya.customer@agrimarket.in").fullName("Priya Sharma")
                .phone("9900112233").role(UserRole.CUSTOMER).preferredLanguage("kn")
                .district("Bengaluru Urban").state("Karnataka").kycStatus("VERIFIED").build());

        addressRepository.save(UserAddress.builder()
                .userId(2L).addressType("FARM_PICKUP").recipientName("Ramesh Reddy").contactPhone("9848011223")
                .streetLine("Plot 42, Kadiyam Canal Road").city("Rajahmundry").district("East Godavari")
                .state("Andhra Pradesh").pincode("533101").defaultAddress(true).build());

        addressRepository.save(UserAddress.builder()
                .userId(3L).addressType("FARM_PICKUP").recipientName("Lakshmi Devi").contactPhone("9876543210")
                .streetLine("Village Jagraon, GT Road").city("Ludhiana").district("Ludhiana")
                .state("Punjab").pincode("142026").defaultAddress(true).build());

        addressRepository.save(UserAddress.builder()
                .userId(4L).addressType("WAREHOUSE").recipientName("Vikram Agro Traders").contactPhone("9820098200")
                .streetLine("APMC Yard Gate 4, Vashi").city("Navi Mumbai").district("Thane")
                .state("Maharashtra").pincode("400703").defaultAddress(true).build());

        addressRepository.save(UserAddress.builder()
                .userId(5L).addressType("DELIVERY").recipientName("Anita Fresh Mart").contactPhone("9811122334")
                .streetLine("Shop 18, Azadpur Mandi Complex").city("New Delhi").district("North Delhi")
                .state("Delhi").pincode("110033").defaultAddress(true).build());

        addressRepository.save(UserAddress.builder()
                .userId(6L).addressType("DELIVERY").recipientName("Priya Sharma").contactPhone("9900112233")
                .streetLine("12th Main, Indiranagar").city("Bengaluru").district("Bengaluru Urban")
                .state("Karnataka").pincode("560038").defaultAddress(true).build());
    }
}
