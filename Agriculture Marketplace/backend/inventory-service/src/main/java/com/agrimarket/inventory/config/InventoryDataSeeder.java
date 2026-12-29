package com.agrimarket.inventory.config;

import com.agrimarket.inventory.entity.ProductStock;
import com.agrimarket.inventory.repository.ProductStockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class InventoryDataSeeder implements CommandLineRunner {

    private final ProductStockRepository stockRepository;

    @Override
    public void run(String... args) {
        if (stockRepository.count() > 0) return;

        stockRepository.saveAll(List.of(
                stock(1L, 2L, 1000, "kg"),
                stock(2L, 3L, 2500, "kg"),
                stock(3L, 3L, 3000, "kg"),
                stock(4L, 2L, 800, "kg"),
                stock(5L, 2L, 600, "kg"),
                stock(6L, 3L, 1200, "kg"),
                stock(7L, 2L, 4000, "kg")
        ));
    }

    private ProductStock stock(long productId, long farmerId, int qty, String unit) {
        BigDecimal q = BigDecimal.valueOf(qty);
        return ProductStock.builder()
                .productId(productId)
                .farmerId(farmerId)
                .totalQuantity(q)
                .availableQuantity(q)
                .reservedQuantity(BigDecimal.ZERO)
                .unit(unit)
                .lowStockThreshold(BigDecimal.valueOf(100))
                .build();
    }
}
