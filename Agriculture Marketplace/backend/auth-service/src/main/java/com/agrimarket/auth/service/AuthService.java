package com.agrimarket.auth.service;

import com.agrimarket.auth.dto.AuthDtos.*;
import com.agrimarket.auth.entity.AuthAuditLog;
import com.agrimarket.auth.entity.AuthUser;
import com.agrimarket.auth.entity.PasswordResetToken;
import com.agrimarket.auth.entity.RefreshToken;
import com.agrimarket.auth.repository.AuthAuditLogRepository;
import com.agrimarket.auth.repository.AuthUserRepository;
import com.agrimarket.auth.repository.PasswordResetTokenRepository;
import com.agrimarket.auth.repository.RefreshTokenRepository;
import com.agrimarket.common.enums.UserRole;
import com.agrimarket.common.events.KafkaTopics;
import com.agrimarket.common.events.MarketplaceEvents.UserRegisteredEvent;
import com.agrimarket.common.exception.BusinessException;
import com.agrimarket.common.exception.ResourceNotFoundException;
import com.agrimarket.common.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthUserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository resetTokenRepository;
    private final AuthAuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (request.getRole() == UserRole.ADMIN) {
            audit("BLOCKED_ADMIN_REGISTRATION", request.getEmail(), "ADMIN", "Public admin registration blocked");
            throw new BusinessException("Administrator accounts cannot be self-registered",
                    HttpStatus.FORBIDDEN, "ADMIN_REGISTRATION_FORBIDDEN");
        }
        if (userRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new BusinessException("An account with this email already exists",
                    HttpStatus.CONFLICT, "EMAIL_EXISTS");
        }

        AuthUser user = AuthUser.builder()
                .email(request.getEmail().trim().toLowerCase())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName().trim())
                .phone(request.getPhone().trim())
                .role(request.getRole())
                .active(true)
                .locked(false)
                .build();
        user = userRepository.save(user);

        audit("USER_REGISTERED", user.getEmail(), user.getRole().name(), "User registered");

        publishUserRegisteredEvent(user, request.getPreferredLanguage(), request.getState());
        return buildAuthResponse(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request, boolean adminPortal) {
        AuthUser user = userRepository.findByEmailIgnoreCase(request.getEmail().trim())
                .orElseThrow(() -> new BusinessException("Invalid email or password",
                        HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            audit("LOGIN_FAILED", user.getEmail(), user.getRole().name(), "Invalid password");
            throw new BusinessException("Invalid email or password",
                    HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS");
        }

        if (!user.isActive() || user.isLocked()) {
            audit("LOGIN_BLOCKED", user.getEmail(), user.getRole().name(), "Account inactive or locked");
            throw new BusinessException("Account is suspended or locked. Contact administrator.",
                    HttpStatus.FORBIDDEN, "ACCOUNT_DISABLED");
        }

        if (adminPortal && user.getRole() != UserRole.ADMIN) {
            audit("ADMIN_LOGIN_DENIED", user.getEmail(), user.getRole().name(), "Non-admin tried admin portal");
            throw new BusinessException("Admin portal access is restricted to administrators only",
                    HttpStatus.FORBIDDEN, "ADMIN_ACCESS_DENIED");
        }

        if (!adminPortal && request.getExpectedRole() != null && request.getExpectedRole() != user.getRole()) {
            audit("ROLE_MISMATCH_LOGIN", user.getEmail(), user.getRole().name(),
                    "Selected " + request.getExpectedRole() + " but registered as " + user.getRole());
            throw new BusinessException(
                    "Selected role (" + request.getExpectedRole() + ") does not match your registered role (" + user.getRole() + ")",
                    HttpStatus.FORBIDDEN, "ROLE_MISMATCH");
        }

        audit("LOGIN_SUCCESS", user.getEmail(), user.getRole().name(), adminPortal ? "Admin login" : "Standard login");
        return buildAuthResponse(user);
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        RefreshToken tokenEntity = refreshTokenRepository.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new BusinessException("Invalid refresh token", HttpStatus.UNAUTHORIZED, "INVALID_TOKEN"));

        if (tokenEntity.isRevoked() || tokenEntity.getExpiresAt().isBefore(Instant.now())) {
            throw new BusinessException("Refresh token expired or revoked", HttpStatus.UNAUTHORIZED, "TOKEN_EXPIRED");
        }

        AuthUser user = userRepository.findById(tokenEntity.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        tokenEntity.setRevoked(true);
        refreshTokenRepository.save(tokenEntity);
        return buildAuthResponse(user);
    }

    @Transactional
    public void logout(Long userId) {
        refreshTokenRepository.deleteByUserId(userId);
        audit("LOGOUT", String.valueOf(userId), null, "User logged out and refresh tokens cleared");
    }

    @Transactional
    public String requestPasswordReset(PasswordResetRequest request) {
        AuthUser user = userRepository.findByEmailIgnoreCase(request.getEmail().trim())
                .orElseThrow(() -> new ResourceNotFoundException("No account found for email: " + request.getEmail()));
        String token = UUID.randomUUID().toString();
        resetTokenRepository.save(PasswordResetToken.builder()
                .token(token)
                .userId(user.getId())
                .expiresAt(Instant.now().plus(30, ChronoUnit.MINUTES))
                .used(false)
                .build());
        audit("PASSWORD_RESET_REQUEST", user.getEmail(), user.getRole().name(), "Reset token issued");
        return token;
    }

    @Transactional
    public void confirmPasswordReset(PasswordResetConfirmRequest request) {
        PasswordResetToken resetToken = resetTokenRepository.findByToken(request.getToken())
                .orElseThrow(() -> new BusinessException("Invalid password reset token", HttpStatus.BAD_REQUEST, "INVALID_RESET_TOKEN"));
        if (resetToken.isUsed() || resetToken.getExpiresAt().isBefore(Instant.now())) {
            throw new BusinessException("Reset token has expired or already been used", HttpStatus.BAD_REQUEST, "EXPIRED_RESET_TOKEN");
        }
        AuthUser user = userRepository.findById(resetToken.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        resetToken.setUsed(true);
        resetTokenRepository.save(resetToken);
        refreshTokenRepository.deleteByUserId(user.getId());
        audit("PASSWORD_RESET_CONFIRMED", user.getEmail(), user.getRole().name(), "Password updated");
    }

    @Transactional
    public AuthResponse changePassword(Long userId, ChangePasswordRequest request) {
        AuthUser user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new BusinessException("Current password is incorrect", HttpStatus.BAD_REQUEST, "INVALID_CURRENT_PASSWORD");
        }
        String newPassword = request.getNewPassword();
        if (passwordEncoder.matches(newPassword, user.getPasswordHash())) {
            throw new BusinessException("New password must be different from the current password",
                    HttpStatus.BAD_REQUEST, "PASSWORD_SAME_AS_CURRENT");
        }
        validatePasswordStrength(newPassword);
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        refreshTokenRepository.deleteByUserId(userId);
        audit("PASSWORD_CHANGED", user.getEmail(), user.getRole().name(),
                "User changed password; all prior refresh tokens revoked and new session issued");
        return buildAuthResponse(user);
    }

    private void validatePasswordStrength(String password) {
        if (password == null || password.length() < 8
                || !password.matches(".*[A-Z].*")
                || !password.matches(".*[a-z].*")
                || !password.matches(".*\\d.*")
                || !password.matches(".*[^A-Za-z0-9].*")) {
            throw new BusinessException(
                    "Password must be at least 8 characters and include uppercase, lowercase, number, and special character",
                    HttpStatus.BAD_REQUEST, "WEAK_PASSWORD");
        }
    }

    @Transactional
    public AuthUser updateAccountStatus(Long userId, AccountStatusRequest request) {
        AuthUser user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        user.setActive(request.isActive());
        user.setLocked(request.isLocked());
        audit("ADMIN_ACCOUNT_STATUS_UPDATED", user.getEmail(), user.getRole().name(),
                "active=" + request.isActive() + ", locked=" + request.isLocked());
        return userRepository.save(user);
    }

    public List<AuthUser> getAllUsers() {
        return userRepository.findAll();
    }

    private AuthResponse buildAuthResponse(AuthUser user) {
        String accessToken = jwtUtils.generateAccessToken(
                user.getId(), user.getEmail(), user.getRole().name(), user.getFullName());
        String refreshToken = jwtUtils.generateRefreshToken(user.getId(), user.getEmail());

        refreshTokenRepository.save(RefreshToken.builder()
                .token(refreshToken)
                .userId(user.getId())
                .expiresAt(Instant.now().plus(7, ChronoUnit.DAYS))
                .revoked(false)
                .build());

        return AuthResponse.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .phone(user.getPhone())
                .role(user.getRole())
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .dashboardRoute(resolveDashboardRoute(user.getRole()))
                .build();
    }

    private String resolveDashboardRoute(UserRole role) {
        return switch (role) {
            case FARMER -> "/dashboard/farmer";
            case WHOLESALER, RETAILER -> "/dashboard/buyer";
            case CUSTOMER -> "/dashboard/customer";
            case ADMIN -> "/dashboard/admin";
        };
    }

    private void publishUserRegisteredEvent(AuthUser user, String preferredLanguage, String state) {
        try {
            UserRegisteredEvent event = UserRegisteredEvent.builder()
                    .userId(user.getId())
                    .email(user.getEmail())
                    .fullName(user.getFullName())
                    .phone(user.getPhone())
                    .role(user.getRole().name())
                    .preferredLanguage(preferredLanguage != null ? preferredLanguage : "en")
                    .state(state != null ? state : "Andhra Pradesh")
                    .build();
            kafkaTemplate.send(KafkaTopics.USER_REGISTERED, String.valueOf(user.getId()), event);
        } catch (Exception ex) {
            log.warn("Could not publish UserRegisteredEvent for user {}: {}", user.getId(), ex.getMessage());
        }
    }

    private void audit(String action, String email, String role, String details) {
        auditLogRepository.save(AuthAuditLog.builder()
                .action(action)
                .email(email)
                .role(role)
                .details(details)
                .build());
    }
}
