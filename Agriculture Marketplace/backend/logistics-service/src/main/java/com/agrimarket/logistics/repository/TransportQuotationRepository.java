package com.agrimarket.logistics.repository;

import com.agrimarket.logistics.entity.TransportQuotation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TransportQuotationRepository extends JpaRepository<TransportQuotation, Long> {
    Optional<TransportQuotation> findByQuoteCode(String quoteCode);
}
