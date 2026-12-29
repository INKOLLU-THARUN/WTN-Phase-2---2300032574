package com.agrimarket.payment.repository;

import com.agrimarket.payment.entity.RefundRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RefundRecordRepository extends JpaRepository<RefundRecord, Long> {
    List<RefundRecord> findByOrderId(Long orderId);
}
