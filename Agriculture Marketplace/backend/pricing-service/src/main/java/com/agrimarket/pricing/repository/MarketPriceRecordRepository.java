package com.agrimarket.pricing.repository;

import com.agrimarket.pricing.entity.MarketPriceRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MarketPriceRecordRepository extends JpaRepository<MarketPriceRecord, Long> {
    List<MarketPriceRecord> findByCommodityContainingIgnoreCase(String commodity);
    List<MarketPriceRecord> findByStateIgnoreCase(String state);
}
