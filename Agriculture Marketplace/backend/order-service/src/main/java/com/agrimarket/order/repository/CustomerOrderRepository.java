package com.agrimarket.order.repository;

import com.agrimarket.order.entity.CustomerOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {
    List<CustomerOrder> findByBuyerIdOrderByCreatedAtDesc(Long buyerId);
    List<CustomerOrder> findByFarmerIdOrderByCreatedAtDesc(Long farmerId);
    Optional<CustomerOrder> findByOrderNumber(String orderNumber);
}
