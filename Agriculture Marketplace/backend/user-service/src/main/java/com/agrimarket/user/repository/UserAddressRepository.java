package com.agrimarket.user.repository;

import com.agrimarket.user.entity.UserAddress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserAddressRepository extends JpaRepository<UserAddress, Long> {
    List<UserAddress> findByUserIdOrderByDefaultAddressDescIdDesc(Long userId);
    List<UserAddress> findByUserIdOrderByDefaultAddressDescActiveLocationDescIdDesc(Long userId);
    Optional<UserAddress> findByIdAndUserId(Long id, Long userId);
}
