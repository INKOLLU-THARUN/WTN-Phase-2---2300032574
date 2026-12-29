package com.agrimarket.auth.config;

import com.agrimarket.auth.entity.AuthUser;
import com.agrimarket.auth.repository.AuthUserRepository;
import com.agrimarket.common.enums.UserRole;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuthDataSeeder implements CommandLineRunner {

    private final AuthUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedUser("admin@agrimarket.in", "Admin@Agri2026", "Platform Administrator", "9000000001", UserRole.ADMIN);
        seedUser("ramesh.farmer@agrimarket.in", "Farmer@2026", "Ramesh Reddy", "9848011223", UserRole.FARMER);
        seedUser("lakshmi.farmer@agrimarket.in", "Farmer@2026", "Lakshmi Devi", "9876543210", UserRole.FARMER);
        seedUser("vikram.wholesale@agrimarket.in", "Buyer@2026", "Vikram Agro Traders", "9820098200", UserRole.WHOLESALER);
        seedUser("anita.retail@agrimarket.in", "Buyer@2026", "Anita Fresh Mart", "9811122334", UserRole.RETAILER);
        seedUser("priya.customer@agrimarket.in", "Customer@2026", "Priya Sharma", "9900112233", UserRole.CUSTOMER);
    }

    private void seedUser(String email, String rawPassword, String fullName, String phone, UserRole role) {
        if (!userRepository.existsByEmailIgnoreCase(email)) {
            userRepository.save(AuthUser.builder()
                    .email(email)
                    .passwordHash(passwordEncoder.encode(rawPassword))
                    .fullName(fullName)
                    .phone(phone)
                    .role(role)
                    .active(true)
                    .locked(false)
                    .build());
            log.info("Seeded {} account: {}", role, email);
        }
    }
}
