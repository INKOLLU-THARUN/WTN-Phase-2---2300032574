package com.agrimarket.user.controller;

import com.agrimarket.common.dto.ApiResponse;
import com.agrimarket.common.exception.BusinessException;
import com.agrimarket.common.security.AuthenticatedUser;
import com.agrimarket.common.security.InternalServiceAuthFilter;
import com.agrimarket.user.dto.UserDtos.*;
import com.agrimarket.user.entity.UserAddress;
import com.agrimarket.user.entity.UserProfile;
import com.agrimarket.user.service.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "Farmer, Buyer, Customer profiles, Indian addresses, and 22-language preferences")
public class UserController {

    private final UserService userService;

    @GetMapping("/languages")
    public ApiResponse<List<Map<String, Object>>> getSupportedLanguages() {
        return ApiResponse.ok(userService.getSupportedLanguages());
    }

    @GetMapping("/public/farmers")
    public ApiResponse<List<UserProfile>> getFarmerHighlights() {
        return ApiResponse.ok(userService.getFarmersPublicHighlights());
    }

    @GetMapping("/public/{userId}/pickup-address")
    public ApiResponse<List<UserAddress>> getPublicPickupAddresses(@PathVariable Long userId) {
        return ApiResponse.ok(userService.getPublicPickupAddresses(userId));
    }

    @PostMapping(value = "/me/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<UserProfile> uploadAvatar(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestPart("file") MultipartFile file) {
        return ApiResponse.ok("Profile picture updated", userService.uploadAvatar(user, file));
    }

    @GetMapping("/avatar/{filename}")
    public ResponseEntity<byte[]> getAvatar(@PathVariable String filename) {
        String lower = filename.toLowerCase();
        MediaType mediaType = MediaType.IMAGE_JPEG;
        if (lower.endsWith(".png")) {
            mediaType = MediaType.IMAGE_PNG;
        } else if (lower.endsWith(".webp")) {
            mediaType = MediaType.parseMediaType("image/webp");
        }
        return ResponseEntity.ok()
                .contentType(mediaType)
                .body(userService.loadAvatar(filename));
    }

    @GetMapping("/me")
    public ApiResponse<UserProfile> getMyProfile(@AuthenticationPrincipal AuthenticatedUser user) {
        return ApiResponse.ok(userService.getOrCreateProfile(user));
    }

    @PutMapping("/me")
    public ApiResponse<UserProfile> updateMyProfile(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody UpdateProfileRequest request) {
        return ApiResponse.ok("Profile updated", userService.updateProfile(user, request));
    }

    @PatchMapping("/me/language")
    public ApiResponse<UserProfile> updateLanguage(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody LanguagePreferenceRequest request) {
        return ApiResponse.ok("Language preference saved", userService.updateLanguage(user, request.getPreferredLanguage()));
    }

    @GetMapping("/me/addresses")
    public ApiResponse<List<UserAddress>> getMyAddresses(@AuthenticationPrincipal AuthenticatedUser user) {
        return ApiResponse.ok(userService.getAddresses(user.getUserId()));
    }

    @PostMapping("/me/addresses")
    public ApiResponse<UserAddress> addMyAddress(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody AddressRequest request) {
        return ApiResponse.ok("Location added", userService.addAddress(user.getUserId(), request));
    }

    @PutMapping("/me/addresses/{addressId}")
    public ApiResponse<UserAddress> updateMyAddress(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long addressId,
            @Valid @RequestBody AddressRequest request) {
        return ApiResponse.ok("Location updated", userService.updateAddress(user.getUserId(), addressId, request));
    }

    @PatchMapping("/me/addresses/{addressId}/default")
    public ApiResponse<UserAddress> setDefaultAddress(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long addressId) {
        return ApiResponse.ok("Default location updated", userService.setDefaultAddress(user.getUserId(), addressId));
    }

    @PatchMapping("/me/addresses/{addressId}/active")
    public ApiResponse<UserAddress> setActiveLocation(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long addressId) {
        return ApiResponse.ok("Active location updated", userService.setActiveLocation(user.getUserId(), addressId));
    }

    @DeleteMapping("/me/addresses/{addressId}")
    public ApiResponse<Void> deleteMyAddress(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long addressId) {
        userService.deleteAddress(user.getUserId(), addressId);
        return ApiResponse.ok("Location deleted", null);
    }

    @GetMapping("/{userId}")
    public ApiResponse<UserProfile> getUserProfile(
            @PathVariable Long userId,
            Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BusinessException("Authentication required", HttpStatus.UNAUTHORIZED, "UNAUTHORIZED");
        }
        boolean isInternal = authentication.getAuthorities().stream()
                .anyMatch(a -> InternalServiceAuthFilter.ROLE_INTERNAL_SERVICE.equals(a.getAuthority()));
        boolean isAllowedUser = authentication.getPrincipal() instanceof AuthenticatedUser authUser
                && (authUser.getUserId().equals(userId) || "ADMIN".equals(authUser.getRole()));
        if (!isInternal && !isAllowedUser) {
            throw new BusinessException("Not authorized to access this user profile", HttpStatus.FORBIDDEN, "FORBIDDEN");
        }
        return ApiResponse.ok(userService.getProfileByUserId(userId));
    }

    @GetMapping("/internal/{userId}/language")
    @PreAuthorize("hasRole('INTERNAL_SERVICE')")
    public ApiResponse<Map<String, Object>> getInternalUserLanguage(@PathVariable Long userId) {
        String preferredLanguage = userService.getPreferredLanguage(userId);
        return ApiResponse.ok(Map.of(
                "userId", userId,
                "preferredLanguage", preferredLanguage
        ));
    }

    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<UserProfile>> getAllUsers() {
        return ApiResponse.ok(userService.getAllProfiles());
    }

    @GetMapping("/admin/metrics")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String, Long>> getUserMetrics() {
        return ApiResponse.ok(userService.getUserMetrics());
    }

    @PatchMapping("/admin/{userId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<UserProfile> updateAccountStatus(
            @PathVariable Long userId,
            @Valid @RequestBody AdminStatusRequest request) {
        return ApiResponse.ok("User status updated", userService.adminUpdateStatus(userId, request));
    }
}
