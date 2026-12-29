package com.agrimarket.auth.service;

import com.agrimarket.auth.dto.AuthDtos.*;
import com.agrimarket.auth.entity.AuthUser;
import com.agrimarket.auth.repository.AuthAuditLogRepository;
import com.agrimarket.auth.repository.AuthUserRepository;
import com.agrimarket.auth.repository.PasswordResetTokenRepository;
import com.agrimarket.auth.repository.RefreshTokenRepository;
import com.agrimarket.common.enums.UserRole;
import com.agrimarket.common.exception.BusinessException;
import com.agrimarket.common.security.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private AuthUserRepository userRepository;
    @Mock private RefreshTokenRepository refreshTokenRepository;
    @Mock private PasswordResetTokenRepository resetTokenRepository;
    @Mock private AuthAuditLogRepository auditLogRepository;
    @Mock private KafkaTemplate<String, Object> kafkaTemplate;

    private PasswordEncoder passwordEncoder;
    private JwtUtils jwtUtils;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        jwtUtils = new JwtUtils("TestSecretKeyMustBeAtLeast256BitsLongForJjwtHmacSha256Signature", 3600000, 86400000);
        authService = new AuthService(userRepository, refreshTokenRepository, resetTokenRepository,
                auditLogRepository, passwordEncoder, jwtUtils, kafkaTemplate);
    }

    @Test
    void register_shouldRejectAdminSelfRegistration() {
        RegisterRequest req = RegisterRequest.builder()
                .fullName("Fake Admin")
                .email("fake@agrimarket.in")
                .phone("9999999999")
                .password("Admin@1234")
                .role(UserRole.ADMIN)
                .build();

        BusinessException ex = assertThrows(BusinessException.class, () -> authService.register(req));
        assertEquals("ADMIN_REGISTRATION_FORBIDDEN", ex.getErrorCode());
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_shouldCreateFarmerAndReturnJwt() {
        RegisterRequest req = RegisterRequest.builder()
                .fullName("Suresh Patel")
                .email("suresh@farm.in")
                .phone("9876500000")
                .password("Farmer@123")
                .role(UserRole.FARMER)
                .preferredLanguage("gu")
                .state("Gujarat")
                .build();

        when(userRepository.existsByEmailIgnoreCase("suresh@farm.in")).thenReturn(false);
        when(userRepository.save(any(AuthUser.class))).thenAnswer(inv -> {
            AuthUser u = inv.getArgument(0);
            u.setId(42L);
            return u;
        });

        AuthResponse res = authService.register(req);

        assertNotNull(res.getAccessToken());
        assertEquals(UserRole.FARMER, res.getRole());
        assertEquals("/dashboard/farmer", res.getDashboardRoute());
        assertEquals(42L, jwtUtils.extractUserId(res.getAccessToken()));
    }

    @Test
    void login_shouldFailWhenSelectedRoleMismatchesRegisteredRole() {
        AuthUser farmer = AuthUser.builder()
                .id(10L)
                .email("farmer@agrimarket.in")
                .passwordHash(passwordEncoder.encode("Secret@123"))
                .fullName("Ramesh")
                .phone("9848011223")
                .role(UserRole.FARMER)
                .active(true)
                .locked(false)
                .build();

        when(userRepository.findByEmailIgnoreCase("farmer@agrimarket.in")).thenReturn(Optional.of(farmer));

        LoginRequest req = LoginRequest.builder()
                .email("farmer@agrimarket.in")
                .password("Secret@123")
                .expectedRole(UserRole.WHOLESALER)
                .build();

        BusinessException ex = assertThrows(BusinessException.class, () -> authService.login(req, false));
        assertEquals("ROLE_MISMATCH", ex.getErrorCode());
    }

    @Test
    void changePassword_revokesAllRefreshTokensAndIssuesFreshPair() {
        AuthUser user = AuthUser.builder()
                .id(10L)
                .email("farmer@agrimarket.in")
                .passwordHash(passwordEncoder.encode("OldPass@123"))
                .fullName("Ramesh")
                .phone("9848011223")
                .role(UserRole.FARMER)
                .active(true)
                .locked(false)
                .build();

        when(userRepository.findById(10L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(AuthUser.class))).thenAnswer(inv -> inv.getArgument(0));

        AuthResponse fresh = authService.changePassword(10L, new ChangePasswordRequest("OldPass@123", "NewPass@456"));

        assertNotNull(fresh.getAccessToken());
        assertNotNull(fresh.getRefreshToken());
        assertTrue(passwordEncoder.matches("NewPass@456", user.getPasswordHash()));
        verify(refreshTokenRepository).deleteByUserId(10L);
        verify(refreshTokenRepository).save(any());
    }

    @Test
    void changePassword_rejectsWrongCurrentPasswordWeakPasswordAndSamePassword() {
        AuthUser user = AuthUser.builder()
                .id(10L)
                .email("farmer@agrimarket.in")
                .passwordHash(passwordEncoder.encode("OldPass@123"))
                .role(UserRole.FARMER)
                .build();

        when(userRepository.findById(10L)).thenReturn(Optional.of(user));

        BusinessException wrong = assertThrows(BusinessException.class,
                () -> authService.changePassword(10L, new ChangePasswordRequest("Wrong@123", "NewPass@456")));
        assertEquals("INVALID_CURRENT_PASSWORD", wrong.getErrorCode());

        BusinessException same = assertThrows(BusinessException.class,
                () -> authService.changePassword(10L, new ChangePasswordRequest("OldPass@123", "OldPass@123")));
        assertEquals("PASSWORD_SAME_AS_CURRENT", same.getErrorCode());

        BusinessException weak = assertThrows(BusinessException.class,
                () -> authService.changePassword(10L, new ChangePasswordRequest("OldPass@123", "simplepass")));
        assertEquals("WEAK_PASSWORD", weak.getErrorCode());

        verify(refreshTokenRepository, never()).deleteByUserId(any());
    }
}
