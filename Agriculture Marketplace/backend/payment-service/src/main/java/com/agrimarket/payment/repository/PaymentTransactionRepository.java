package com.agrimarket.payment.repository;

import com.agrimarket.payment.entity.PaymentTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {
    Optional<PaymentTransaction> findByIdempotencyKey(String idempotencyKey);
    Optional<PaymentTransaction> findByGatewayOrderId(String gatewayOrderId);
    Optional<PaymentTransaction> findByOrderId(Long orderId);
    List<PaymentTransaction> findByBuyerIdOrderByCreatedAtDesc(Long buyerId);
    List<PaymentTransaction> findByFarmerIdOrderByCreatedAtDesc(Long farmerId);
}
