package com.agrimarket.user.repository;

import com.agrimarket.common.enums.UserRole;
import com.agrimarket.user.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {
    Optional<UserProfile> findByUserId(Long userId);
    List<UserProfile> findByRole(UserRole role);
    long countByRole(UserRole role);
}
