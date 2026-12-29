package com.agrimarket.auth.dto;

import com.agrimarket.common.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

public class AuthDtos {

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class RegisterRequest {
        @NotBlank(message = "Full name is required")
        @Size(min = 2, max = 120)
        private String fullName;

        @NotBlank(message = "Email is required")
        @Email(message = "Valid email is required")
        private String email;

        @NotBlank(message = "Phone is required")
        @Size(min = 10, max = 15)
        private String phone;

        @NotBlank(message = "Password is required")
        @Size(min = 8, message = "Password must be at least 8 characters")
        private String password;

        @NotNull(message = "User role is required")
        private UserRole role;

        private String preferredLanguage;
        private String state;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class LoginRequest {
        @NotBlank(message = "Email is required")
        @Email
        private String email;

        @NotBlank(message = "Password is required")
        private String password;

        // Optional UI role selector; verified strictly against backend registered role
        private UserRole expectedRole;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AuthResponse {
        private Long userId;
        private String email;
        private String fullName;
        private String phone;
        private UserRole role;
        private String accessToken;
        private String refreshToken;
        private String dashboardRoute;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class RefreshTokenRequest {
        @NotBlank
        private String refreshToken;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class PasswordResetRequest {
        @NotBlank @Email
        private String email;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class PasswordResetConfirmRequest {
        @NotBlank
        private String token;
        @NotBlank @Size(min = 8)
        private String newPassword;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class ChangePasswordRequest {
        @NotBlank
        private String currentPassword;
        @NotBlank @Size(min = 8)
        private String newPassword;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class AccountStatusRequest {
        private boolean active;
        private boolean locked;
    }
}
