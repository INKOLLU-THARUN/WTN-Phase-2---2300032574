package com.agrimarket.inventory.service;

import com.agrimarket.common.exception.BusinessException;
import com.agrimarket.inventory.dto.InventoryDtos.ReserveItem;
import com.agrimarket.inventory.dto.InventoryDtos.ReserveStockRequest;
import com.agrimarket.inventory.entity.ProductStock;
import com.agrimarket.inventory.entity.StockReservation;
import com.agrimarket.inventory.repository.ProductStockRepository;
import com.agrimarket.inventory.repository.StockReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock private ProductStockRepository stockRepository;
    @Mock private StockReservationRepository reservationRepository;
    @Mock private KafkaTemplate<String, Object> kafkaTemplate;

    private InventoryService inventoryService;

    @BeforeEach
    void setUp() {
        inventoryService = new InventoryService(stockRepository, reservationRepository, kafkaTemplate);
    }

    @Test
    void reserveConfirmAndRelease_shouldMatchWorkflowExample() {
        ProductStock riceStock = ProductStock.builder()
                .productId(1L).farmerId(2L)
                .totalQuantity(BigDecimal.valueOf(1000))
                .availableQuantity(BigDecimal.valueOf(1000))
                .reservedQuantity(BigDecimal.ZERO)
                .unit("kg").build();

        when(reservationRepository.findByOrderId(50L)).thenReturn(Collections.emptyList());
        when(stockRepository.findByProductIdForUpdate(1L)).thenReturn(Optional.of(riceStock));
        when(stockRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(reservationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var req = ReserveStockRequest.builder()
                .orderId(50L)
                .items(List.of(ReserveItem.builder().productId(1L).quantity(BigDecimal.valueOf(300)).build()))
                .build();

        List<StockReservation> reserved = inventoryService.reserveStock(req);
        assertEquals(1, reserved.size());
        assertEquals(0, BigDecimal.valueOf(700).compareTo(riceStock.getAvailableQuantity()));
        assertEquals(0, BigDecimal.valueOf(300).compareTo(riceStock.getReservedQuantity()));

        when(reservationRepository.findByOrderId(50L)).thenReturn(List.of(
                StockReservation.builder().orderId(50L).productId(1L).quantity(BigDecimal.valueOf(300))
                        .status("RESERVED").expiresAt(Instant.now().plusSeconds(300)).build()
        ));

        inventoryService.confirmReservation(50L);
        assertEquals(0, BigDecimal.valueOf(700).compareTo(riceStock.getTotalQuantity()));
        assertEquals(0, BigDecimal.ZERO.compareTo(riceStock.getReservedQuantity()));
    }

    @Test
    void reserve_shouldRejectOverselling() {
        ProductStock stock = ProductStock.builder()
                .productId(1L).farmerId(2L)
                .totalQuantity(BigDecimal.valueOf(200))
                .availableQuantity(BigDecimal.valueOf(200))
                .reservedQuantity(BigDecimal.ZERO)
                .unit("kg").build();

        when(reservationRepository.findByOrderId(51L)).thenReturn(Collections.emptyList());
        when(stockRepository.findByProductIdForUpdate(1L)).thenReturn(Optional.of(stock));

        var req = ReserveStockRequest.builder()
                .orderId(51L)
                .items(List.of(ReserveItem.builder().productId(1L).quantity(BigDecimal.valueOf(500)).build()))
                .build();

        BusinessException ex = assertThrows(BusinessException.class, () -> inventoryService.reserveStock(req));
        assertEquals("INSUFFICIENT_STOCK", ex.getErrorCode());
    }

    @Test
    void confirmReservation_afterExpiry_reallocatesWhenAvailable() {
        ProductStock stock = ProductStock.builder()
                .productId(1L).farmerId(2L)
                .totalQuantity(BigDecimal.valueOf(500))
                .availableQuantity(BigDecimal.valueOf(500))
                .reservedQuantity(BigDecimal.ZERO)
                .unit("kg").build();
        StockReservation expired = StockReservation.builder()
                .orderId(70L).productId(1L).quantity(BigDecimal.valueOf(100))
                .status("EXPIRED").expiresAt(Instant.now().minusSeconds(60)).build();

        when(reservationRepository.findByOrderId(70L)).thenReturn(List.of(expired));
        when(stockRepository.findByProductIdForUpdate(1L)).thenReturn(Optional.of(stock));

        inventoryService.confirmReservation(70L);
        assertEquals("CONFIRMED", expired.getStatus());
        assertEquals(0, BigDecimal.valueOf(400).compareTo(stock.getAvailableQuantity()));
        assertEquals(0, BigDecimal.valueOf(400).compareTo(stock.getTotalQuantity()));
    }

    @Test
    void confirmReservation_afterExpiry_failsWhenStockUnavailable() {
        ProductStock stock = ProductStock.builder()
                .productId(1L).farmerId(2L)
                .totalQuantity(BigDecimal.valueOf(50))
                .availableQuantity(BigDecimal.valueOf(50))
                .reservedQuantity(BigDecimal.ZERO)
                .unit("kg").build();
        StockReservation expired = StockReservation.builder()
                .orderId(71L).productId(1L).quantity(BigDecimal.valueOf(100))
                .status("EXPIRED").expiresAt(Instant.now().minusSeconds(60)).build();

        when(reservationRepository.findByOrderId(71L)).thenReturn(List.of(expired));
        when(stockRepository.findByProductIdForUpdate(1L)).thenReturn(Optional.of(stock));

        BusinessException ex = assertThrows(BusinessException.class, () -> inventoryService.confirmReservation(71L));
        assertEquals("STOCK_EXPIRED_UNAVAILABLE", ex.getErrorCode());
        assertEquals("CONFIRMATION_FAILED", expired.getStatus());
    }
}
