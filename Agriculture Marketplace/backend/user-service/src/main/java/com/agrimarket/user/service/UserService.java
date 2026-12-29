package com.agrimarket.user.service;

import com.agrimarket.common.enums.IndianLanguage;
import com.agrimarket.common.enums.UserRole;
import com.agrimarket.common.events.KafkaTopics;
import com.agrimarket.common.events.MarketplaceEvents.UserRegisteredEvent;
import com.agrimarket.common.exception.BusinessException;
import com.agrimarket.common.exception.ResourceNotFoundException;
import com.agrimarket.common.security.AuthenticatedUser;
import com.agrimarket.user.dto.UserDtos.*;
import com.agrimarket.user.entity.UserAddress;
import com.agrimarket.user.entity.UserProfile;
import com.agrimarket.user.repository.UserAddressRepository;
import com.agrimarket.user.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private static final Set<String> ALLOWED_AVATAR_MIME_TYPES = Set.of("image/jpeg", "image/png", "image/webp");
    private static final long MAX_AVATAR_SIZE_BYTES = 5 * 1024 * 1024;
    private static final Set<String> VALID_ADDRESS_TYPES = Set.of(
            "FARM", "FARM_PICKUP", "RESIDENTIAL", "BUSINESS", "WAREHOUSE", "DELIVERY");
    private static final Set<String> PUBLIC_PICKUP_TYPES = Set.of("FARM", "FARM_PICKUP", "WAREHOUSE");

    private final UserProfileRepository profileRepository;
    private final UserAddressRepository addressRepository;

    @Value("${app.avatar-dir:uploads/avatars}")
    private String avatarDir;

    @KafkaListener(topics = KafkaTopics.USER_REGISTERED, groupId = "user-service-group")
    @Transactional
    public void onUserRegistered(UserRegisteredEvent event) {
        if (profileRepository.findByUserId(event.getUserId()).isPresent()) {
            return; // idempotent check
        }
        UserRole role = UserRole.valueOf(event.getRole());
        IndianLanguage lang = IndianLanguage.fromCode(event.getPreferredLanguage());
        UserProfile profile = UserProfile.builder()
                .userId(event.getUserId())
                .email(event.getEmail())
                .fullName(event.getFullName())
                .phone(event.getPhone())
                .role(role)
                .preferredLanguage(lang.getCode())
                .state(event.getState() != null ? event.getState() : "Andhra Pradesh")
                .accountStatus("ACTIVE")
                .kycStatus(role == UserRole.FARMER ? "PENDING" : "VERIFIED")
                .build();
        profileRepository.save(profile);
        log.info("Initialized UserProfile from Kafka event for userId={} ({})", event.getUserId(), role);
    }

    @Transactional
    public UserProfile getOrCreateProfile(AuthenticatedUser authUser) {
        return profileRepository.findByUserId(authUser.getUserId())
                .orElseGet(() -> profileRepository.save(UserProfile.builder()
                        .userId(authUser.getUserId())
                        .email(authUser.getEmail())
                        .fullName(authUser.getFullName() != null ? authUser.getFullName() : authUser.getEmail())
                        .phone("9000000000")
                        .role(UserRole.valueOf(authUser.getRole()))
                        .preferredLanguage("en")
                        .accountStatus("ACTIVE")
                        .build()));
    }

    public UserProfile getProfileByUserId(Long userId) {
        return profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User profile not found for userId: " + userId));
    }

    public String getPreferredLanguage(Long userId) {
        return profileRepository.findByUserId(userId)
                .map(UserProfile::getPreferredLanguage)
                .filter(lang -> lang != null && !lang.isBlank())
                .orElse("en");
    }

    @Transactional
    public UserProfile updateProfile(AuthenticatedUser authUser, UpdateProfileRequest req) {
        UserProfile profile = getOrCreateProfile(authUser);
        if (req.getFullName() != null && !req.getFullName().isBlank()) {
            profile.setFullName(req.getFullName().trim());
        }
        if (req.getPhone() != null && !req.getPhone().isBlank()) {
            profile.setPhone(req.getPhone().trim());
        }
        if (req.getPreferredLanguage() != null && !req.getPreferredLanguage().isBlank()) {
            profile.setPreferredLanguage(IndianLanguage.fromCode(req.getPreferredLanguage()).getCode());
        }
        if (req.getProfileImageUrl() != null && !req.getProfileImageUrl().isBlank()) {
            profile.setProfileImageUrl(req.getProfileImageUrl().trim());
        }
        if (req.getGender() != null) profile.setGender(req.getGender().trim());
        if (req.getBusinessType() != null) profile.setBusinessType(req.getBusinessType().trim());
        if (req.getPreferredContactMethod() != null) profile.setPreferredContactMethod(req.getPreferredContactMethod().trim());
        if (req.getFarmName() != null) profile.setFarmName(req.getFarmName().trim());
        if (req.getDistrict() != null) profile.setDistrict(req.getDistrict().trim());
        if (req.getState() != null) profile.setState(req.getState().trim());
        if (req.getFarmAreaAcres() != null) profile.setFarmAreaAcres(req.getFarmAreaAcres());
        if (req.getPrimaryCrops() != null) profile.setPrimaryCrops(req.getPrimaryCrops().trim());
        if (req.getBusinessName() != null) profile.setBusinessName(req.getBusinessName().trim());
        if (req.getGstNumber() != null) profile.setGstNumber(req.getGstNumber().trim());
        if (req.getTradeLicenseNumber() != null) profile.setTradeLicenseNumber(req.getTradeLicenseNumber().trim());
        return profileRepository.save(profile);
    }

    @Transactional
    public UserProfile uploadAvatar(AuthenticatedUser authUser, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("Profile picture file cannot be empty", HttpStatus.BAD_REQUEST, "EMPTY_FILE");
        }
        if (file.getSize() > MAX_AVATAR_SIZE_BYTES) {
            throw new BusinessException("Profile picture exceeds 5 MB limit", HttpStatus.BAD_REQUEST, "FILE_TOO_LARGE");
        }
        if (file.getContentType() == null || !ALLOWED_AVATAR_MIME_TYPES.contains(file.getContentType())) {
            throw new BusinessException("Only JPEG, PNG, and WebP profile pictures are permitted",
                    HttpStatus.BAD_REQUEST, "INVALID_FILE_TYPE");
        }
        try {
            Path dir = Paths.get(avatarDir).toAbsolutePath().normalize();
            Files.createDirectories(dir);
            String ext = switch (file.getContentType()) {
                case "image/png" -> ".png";
                case "image/webp" -> ".webp";
                default -> ".jpg";
            };
            String filename = "avatar-" + authUser.getUserId() + "-" + UUID.randomUUID() + ext;
            Files.copy(file.getInputStream(), dir.resolve(filename));

            UserProfile profile = getOrCreateProfile(authUser);
            profile.setProfileImageUrl("/api/users/avatar/" + filename);
            return profileRepository.save(profile);
        } catch (IOException ex) {
            throw new BusinessException("Failed to store profile picture", HttpStatus.INTERNAL_SERVER_ERROR, "UPLOAD_FAILED");
        }
    }

    public byte[] loadAvatar(String filename) {
        if (filename == null || filename.isBlank()
                || filename.contains("..") || filename.contains("/") || filename.contains("\\")
                || filename.indexOf('\0') >= 0) {
            throw new BusinessException("Invalid filename", HttpStatus.BAD_REQUEST, "INVALID_FILENAME");
        }
        try {
            Path baseDir = Paths.get(avatarDir).toAbsolutePath().normalize().toRealPath();
            Path resolved = baseDir.resolve(filename).normalize();
            if (!resolved.startsWith(baseDir) || !Files.exists(resolved)) {
                throw new ResourceNotFoundException("Profile picture not found");
            }
            Path realFile = resolved.toRealPath();
            if (!realFile.startsWith(baseDir) || !Files.isRegularFile(realFile)) {
                throw new BusinessException("Invalid filename", HttpStatus.BAD_REQUEST, "INVALID_FILENAME");
            }
            return Files.readAllBytes(realFile);
        } catch (BusinessException ex) {
            throw ex;
        } catch (IOException ex) {
            throw new ResourceNotFoundException("Profile picture not found");
        }
    }

    @Transactional
    public UserProfile updateLanguage(AuthenticatedUser authUser, String languageCode) {
        UserProfile profile = getOrCreateProfile(authUser);
        IndianLanguage lang = IndianLanguage.fromCode(languageCode);
        profile.setPreferredLanguage(lang.getCode());
        return profileRepository.save(profile);
    }

    public List<UserAddress> getAddresses(Long userId) {
        return addressRepository.findByUserIdOrderByDefaultAddressDescActiveLocationDescIdDesc(userId);
    }

    public List<UserAddress> getPublicPickupAddresses(Long userId) {
        return addressRepository.findByUserIdOrderByDefaultAddressDescActiveLocationDescIdDesc(userId).stream()
                .filter(a -> a.getAddressType() != null && PUBLIC_PICKUP_TYPES.contains(a.getAddressType().toUpperCase()))
                .toList();
    }

    @Transactional
    public UserAddress addAddress(Long userId, AddressRequest req) {
        String normalizedType = normalizeAddressType(req.getAddressType());
        List<UserAddress> existing = addressRepository.findByUserIdOrderByDefaultAddressDescActiveLocationDescIdDesc(userId);
        boolean isFirst = existing.isEmpty();
        boolean makeDefault = isFirst || req.isDefaultAddress();
        boolean makeActive = isFirst || req.isActiveLocation();

        if (makeDefault && !existing.isEmpty()) {
            existing.forEach(a -> a.setDefaultAddress(false));
        }
        if (makeActive && !existing.isEmpty()) {
            existing.forEach(a -> a.setActiveLocation(false));
        }
        if ((makeDefault || makeActive) && !existing.isEmpty()) {
            addressRepository.saveAll(existing);
        }

        UserAddress address = UserAddress.builder()
                .userId(userId)
                .locationName(trimOrNull(req.getLocationName()))
                .addressType(normalizedType)
                .recipientName(req.getRecipientName().trim())
                .contactPhone(req.getContactPhone().trim())
                .streetLine(req.getStreetLine().trim())
                .village(trimOrNull(req.getVillage()))
                .mandal(trimOrNull(req.getMandal()))
                .city(req.getCity().trim())
                .district(req.getDistrict().trim())
                .state(req.getState().trim())
                .pincode(req.getPincode().trim())
                .latitude(req.getLatitude())
                .longitude(req.getLongitude())
                .landArea(req.getLandArea())
                .landAreaUnit(trimOrNull(req.getLandAreaUnit()))
                .ownershipType(trimOrNull(req.getOwnershipType()))
                .notes(trimOrNull(req.getNotes()))
                .defaultAddress(makeDefault)
                .activeLocation(makeActive)
                .build();
        return addressRepository.save(address);
    }

    @Transactional
    public UserAddress updateAddress(Long userId, Long addressId, AddressRequest req) {
        UserAddress target = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Location not found"));
        String normalizedType = normalizeAddressType(req.getAddressType());

        List<UserAddress> all = addressRepository.findByUserIdOrderByDefaultAddressDescActiveLocationDescIdDesc(userId);
        if (req.isDefaultAddress()) {
            all.forEach(a -> a.setDefaultAddress(a.getId().equals(addressId)));
            addressRepository.saveAll(all);
            target.setDefaultAddress(true);
        }
        if (req.isActiveLocation()) {
            all.forEach(a -> a.setActiveLocation(a.getId().equals(addressId)));
            addressRepository.saveAll(all);
            target.setActiveLocation(true);
        }

        target.setLocationName(trimOrNull(req.getLocationName()));
        target.setAddressType(normalizedType);
        target.setRecipientName(req.getRecipientName().trim());
        target.setContactPhone(req.getContactPhone().trim());
        target.setStreetLine(req.getStreetLine().trim());
        target.setVillage(trimOrNull(req.getVillage()));
        target.setMandal(trimOrNull(req.getMandal()));
        target.setCity(req.getCity().trim());
        target.setDistrict(req.getDistrict().trim());
        target.setState(req.getState().trim());
        target.setPincode(req.getPincode().trim());
        if (req.getLatitude() != null) target.setLatitude(req.getLatitude());
        if (req.getLongitude() != null) target.setLongitude(req.getLongitude());
        if (req.getLandArea() != null) target.setLandArea(req.getLandArea());
        if (req.getLandAreaUnit() != null) target.setLandAreaUnit(trimOrNull(req.getLandAreaUnit()));
        if (req.getOwnershipType() != null) target.setOwnershipType(trimOrNull(req.getOwnershipType()));
        if (req.getNotes() != null) target.setNotes(trimOrNull(req.getNotes()));
        return addressRepository.save(target);
    }

    @Transactional
    public UserAddress setDefaultAddress(Long userId, Long addressId) {
        UserAddress target = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Location not found"));
        List<UserAddress> all = addressRepository.findByUserIdOrderByDefaultAddressDescActiveLocationDescIdDesc(userId);
        for (UserAddress a : all) {
            a.setDefaultAddress(a.getId().equals(addressId));
        }
        addressRepository.saveAll(all);
        target.setDefaultAddress(true);
        return target;
    }

    @Transactional
    public UserAddress setActiveLocation(Long userId, Long addressId) {
        UserAddress target = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Location not found"));
        List<UserAddress> all = addressRepository.findByUserIdOrderByDefaultAddressDescActiveLocationDescIdDesc(userId);
        for (UserAddress a : all) {
            a.setActiveLocation(a.getId().equals(addressId));
        }
        addressRepository.saveAll(all);
        target.setActiveLocation(true);
        return target;
    }

    @Transactional
    public void deleteAddress(Long userId, Long addressId) {
        UserAddress address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));
        boolean wasDefault = address.isDefaultAddress();
        boolean wasActive = address.isActiveLocation();
        addressRepository.delete(address);
        if (wasDefault || wasActive) {
            List<UserAddress> remaining = addressRepository
                    .findByUserIdOrderByDefaultAddressDescActiveLocationDescIdDesc(userId);
            if (!remaining.isEmpty()) {
                UserAddress replacement = remaining.get(0);
                if (wasDefault) replacement.setDefaultAddress(true);
                if (wasActive) replacement.setActiveLocation(true);
                addressRepository.save(replacement);
            }
        }
    }

    private String normalizeAddressType(String addressType) {
        String upper = addressType == null ? "" : addressType.trim().toUpperCase();
        if (!VALID_ADDRESS_TYPES.contains(upper)) {
            throw new BusinessException("Unsupported location type: " + addressType,
                    HttpStatus.BAD_REQUEST, "INVALID_ADDRESS_TYPE");
        }
        return upper;
    }

    private String trimOrNull(String val) {
        if (val == null) return null;
        String trimmed = val.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public List<UserProfile> getAllProfiles() {
        return profileRepository.findAll();
    }

    public List<UserProfile> getFarmersPublicHighlights() {
        return profileRepository.findByRole(UserRole.FARMER);
    }

    @Transactional
    public UserProfile adminUpdateStatus(Long userId, AdminStatusRequest req) {
        UserProfile profile = getProfileByUserId(userId);
        profile.setAccountStatus(req.getAccountStatus());
        if (req.getKycStatus() != null) {
            profile.setKycStatus(req.getKycStatus());
        }
        return profileRepository.save(profile);
    }

    public Map<String, Long> getUserMetrics() {
        return Map.of(
                "totalUsers", profileRepository.count(),
                "totalFarmers", profileRepository.countByRole(UserRole.FARMER),
                "totalWholesalers", profileRepository.countByRole(UserRole.WHOLESALER),
                "totalRetailers", profileRepository.countByRole(UserRole.RETAILER),
                "totalCustomers", profileRepository.countByRole(UserRole.CUSTOMER)
        );
    }

    public List<Map<String, Object>> getSupportedLanguages() {
        return Arrays.stream(IndianLanguage.values())
                .map(lang -> Map.<String, Object>of(
                        "code", lang.getCode(),
                        "englishName", lang.getEnglishName(),
                        "nativeName", lang.getNativeName(),
                        "rtl", lang.isRtl()
                ))
                .toList();
    }
}
