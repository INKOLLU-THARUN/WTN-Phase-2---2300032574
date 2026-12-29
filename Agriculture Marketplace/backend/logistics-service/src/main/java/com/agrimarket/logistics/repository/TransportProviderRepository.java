package com.agrimarket.logistics.repository;

import com.agrimarket.logistics.entity.TransportProvider;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TransportProviderRepository extends JpaRepository<TransportProvider, Long> {
    List<TransportProvider> findByActiveTrue();
    Optional<TransportProvider> findByProviderCode(String providerCode);
}
