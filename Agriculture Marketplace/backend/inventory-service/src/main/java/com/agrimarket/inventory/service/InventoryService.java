package com.agrimarket.inventory.service;

import com.agrimarket.common.events.KafkaTopics;
import com.agrimarket.common.events.MarketplaceEvents.PaymentEvent;
import com.agrimarket.common.events.MarketplaceEvents.ProductEvent;
import com.agrimarket.common.events.MarketplaceEvents.StockEvent;
import com.agrimarket.common.exception.BusinessException;
import com.agrimarket.common.exception.ResourceNotFoundException;
import com.agrimarket.inventory.dto.InventoryDtos.*;
import com.agrimarket.inventory.entity.ProductStock;
import com.agrimarket.inventory.entity.StockReservation;
import com.agrimarket.inventory.repository.ProductStockRepository;
import com.agrimarket.inventory.repository.StockReservationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryService {

    private final ProductStockRepository stockRepository;
    private final StockReservationRepository reservationRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public ProductStock getByProductId(Long productId) {
        return stockRepository.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Stock not found for product: " + productId));
    }

    public List<ProductStock> getFarmerInventory(Long farmerId) {
        return stockRepository.findByFarmerId(farmerId);
    }

    @KafkaListener(topics = KafkaTopics.PRODUCT_CREATED, groupId = "inventory-service-group")
    @Transactional
    public void onProductCreated(ProductEvent event) {
        if (stockRepository.findByProductId(event.getProductId()).isPresent()) {
            return;
        }
        BigDecimal qty = event.getAvailableQuantity() != null ? event.getAvailableQuantity() : BigDecimal.ZERO;
        stockRepository.save(ProductStock.builder()
                .productId(event.getProductId())
                .farmerId(event.getFarmerId())
                .totalQuantity(qty)
                .availableQuantity(qty)
                .reservedQuantity(BigDecimal.ZERO)
                .unit(event.getUnit() != null ? event.getUnit() : "kg")
                .build());
    }

    @Transactional
    public ProductStock upsertFarmerStock(Long farmerId, StockUpsertRequest req) {
        ProductStock stock = stockRepository.findByProductIdForUpdate(req.getProductId())
                .orElse(ProductStock.builder()
                        .productId(req.getProductId())
                        .farmerId(farmerId)
                        .reservedQuantity(BigDecimal.ZERO)
                        .build());

        if (!stock.getFarmerId().equals(farmerId)) {
            throw new BusinessException("Only the owning farmer can update stock", HttpStatus.FORBIDDEN, "NOT_OWNER");
        }
        stock.setAvailableQuantity(req.getAvailableQuantity());
        stock.setTotalQuantity(req.getAvailableQuantity().add(stock.getReservedQuantity()));
        stock.setUnit(req.getUnit());
        if (req.getLowStockThreshold() != null) {
            stock.setLowStockThreshold(req.getLowStockThreshold());
        }
        return stockRepository.save(stock);
    }

    /**
     * Pessimistic row-level lock prevents overselling during concurrent checkout attempts.
     */
    @Transactional
    public List<StockReservation> reserveStock(ReserveStockRequest request) {
        List<StockReservation> existing = reservationRepository.findByOrderId(request.getOrderId());
        if (!existing.isEmpty()) {
            return existing; // idempotent
        }

        List<StockReservation> saved = new ArrayList<>();
        Instant expiry = Instant.now().plus(15, ChronoUnit.MINUTES);

        for (ReserveItem item : request.getItems()) {
            ProductStock stock = stockRepository.findByProductIdForUpdate(item.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Stock not initialized for product: " + item.getProductId()));

            if (stock.getAvailableQuantity().compareTo(item.getQuantity()) < 0) {
                throw new BusinessException(
                        "Insufficient available stock for product " + item.getProductId()
                                + " (available: " + stock.getAvailableQuantity() + " " + stock.getUnit() + ")",
                        HttpStatus.CONFLICT, "INSUFFICIENT_STOCK");
            }

            stock.setAvailableQuantity(stock.getAvailableQuantity().subtract(item.getQuantity()));
            stock.setReservedQuantity(stock.getReservedQuantity().add(item.getQuantity()));
            stockRepository.save(stock);

            StockReservation res = reservationRepository.save(StockReservation.builder()
                    .orderId(request.getOrderId())
                    .productId(item.getProductId())
                    .quantity(item.getQuantity())
                    .status("RESERVED")
                    .expiresAt(expiry)
                    .build());
            saved.add(res);

            publishStockEvent(KafkaTopics.STOCK_RESERVED, request.getOrderId(), stock, item.getQuantity(), "RESERVED", "Checkout reservation");
        }
        return saved;
    }

    @Transactional
    public void confirmReservation(Long orderId) {
        List<StockReservation> reservations = reservationRepository.findByOrderId(orderId);
        for (StockReservation res : reservations) {
            if ("CONFIRMED".equals(res.getStatus())) {
                continue; // idempotent
            }
            ProductStock stock = stockRepository.findByProductIdForUpdate(res.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Stock missing"));

            if ("RESERVED".equals(res.getStatus())) {
                stock.setReservedQuantity(stock.getReservedQuantity().subtract(res.getQuantity()).max(BigDecimal.ZERO));
                stock.setTotalQuantity(stock.getTotalQuantity().subtract(res.getQuantity()).max(BigDecimal.ZERO));
                stockRepository.save(stock);

                res.setStatus("CONFIRMED");
                reservationRepository.save(res);
            } else if ("EXPIRED".equals(res.getStatus()) || "RELEASED".equals(res.getStatus())) {
                // Late payment after expiry: re-acquire under pessimistic row lock only if stock is still available
                if (stock.getAvailableQuantity().compareTo(res.getQuantity()) < 0) {
                    res.setStatus("CONFIRMATION_FAILED");
                    reservationRepository.save(res);
                    publishStockEvent(KafkaTopics.STOCK_RELEASED, orderId, stock, res.getQuantity(),
                            "CONFIRMATION_FAILED", "INSUFFICIENT_STOCK_AFTER_EXPIRY");
                    throw new BusinessException(
                            "Late payment received after reservation expired and stock is no longer available for product " + res.getProductId(),
                            HttpStatus.CONFLICT, "STOCK_EXPIRED_UNAVAILABLE");
                }
                stock.setAvailableQuantity(stock.getAvailableQuantity().subtract(res.getQuantity()));
                stock.setTotalQuantity(stock.getTotalQuantity().subtract(res.getQuantity()).max(BigDecimal.ZERO));
                stockRepository.save(stock);

                res.setStatus("CONFIRMED");
                reservationRepository.save(res);
                log.info("Late payment confirmed by re-allocating available stock for orderId={}, productId={}",
                        orderId, res.getProductId());
            }
        }
    }

    @Transactional
    public void releaseReservation(Long orderId, String reason) {
        List<StockReservation> reservations = reservationRepository.findByOrderId(orderId);
        for (StockReservation res : reservations) {
            if (!"RESERVED".equals(res.getStatus())) continue;
            ProductStock stock = stockRepository.findByProductIdForUpdate(res.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Stock missing"));

            stock.setReservedQuantity(stock.getReservedQuantity().subtract(res.getQuantity()).max(BigDecimal.ZERO));
            stock.setAvailableQuantity(stock.getAvailableQuantity().add(res.getQuantity()));
            stockRepository.save(stock);

            res.setStatus("EXPIRED".equals(reason) ? "EXPIRED" : "RELEASED");
            reservationRepository.save(res);

            publishStockEvent(KafkaTopics.STOCK_RELEASED, orderId, stock, res.getQuantity(), res.getStatus(), reason);
        }
    }

    @KafkaListener(topics = KafkaTopics.PAYMENT_SUCCESSFUL, groupId = "inventory-service-group")
    @Transactional
    public void onPaymentSuccessful(PaymentEvent event) {
        confirmReservation(event.getOrderId());
    }

    @KafkaListener(topics = KafkaTopics.PAYMENT_FAILED, groupId = "inventory-service-group")
    @Transactional
    public void onPaymentFailed(PaymentEvent event) {
        releaseReservation(event.getOrderId(), "Payment failed: " + event.getFailureReason());
    }

    @Scheduled(fixedDelay = 60000)
    @Transactional
    public void releaseExpiredReservations() {
        List<StockReservation> expired = reservationRepository.findByStatusAndExpiresAtBefore("RESERVED", Instant.now());
        expired.stream().map(StockReservation::getOrderId).distinct()
                .forEach(orderId -> releaseReservation(orderId, "EXPIRED"));
    }

    private void publishStockEvent(String topic, Long orderId, ProductStock stock, BigDecimal qty, String status, String reason) {
        try {
            kafkaTemplate.send(topic, String.valueOf(stock.getProductId()), StockEvent.builder()
                    .orderId(orderId)
                    .productId(stock.getProductId())
                    .farmerId(stock.getFarmerId())
                    .quantity(qty)
                    .remainingAvailable(stock.getAvailableQuantity())
                    .status(status)
                    .reason(reason)
                    .build());
        } catch (Exception ex) {
            log.warn("Failed to publish {} for product {}: {}", topic, stock.getProductId(), ex.getMessage());
        }
    }
}
