package com.agrimarket.order.service;

import com.agrimarket.common.exception.BusinessException;
import com.agrimarket.common.security.AuthenticatedUser;
import com.agrimarket.order.entity.CustomerOrder;
import com.agrimarket.order.entity.OrderItem;
import com.agrimarket.order.repository.CustomerOrderRepository;
import com.agrimarket.order.service.AnalyticsService.AnalyticsFilter;
import com.agrimarket.order.service.AnalyticsService.AnalyticsResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceTest {

    @Mock private CustomerOrderRepository orderRepository;

    private AnalyticsService analyticsService;
    private AnalyticsPdfGenerator pdfGenerator;

    @BeforeEach
    void setUp() {
        analyticsService = new AnalyticsService(orderRepository);
        pdfGenerator = new AnalyticsPdfGenerator();
    }

    @Test
    void farmerAnalytics_scopesToOwnOrdersFiltersAndGeneratesValidPdf() {
        CustomerOrder delivered = CustomerOrder.builder()
                .id(1L).orderNumber("ORD-1").buyerId(4L).buyerName("Priya").farmerId(2L).farmerName("Ramesh")
                .status("DELIVERED").farmerProceeds(new BigDecimal("1000.00")).grandTotal(new BigDecimal("1100.00"))
                .createdAt(Instant.parse("2026-12-10T10:00:00Z"))
                .items(List.of(OrderItem.builder().productId(10L).productName("Rice").unit("kg")
                        .quantity(new BigDecimal("25")).lineTotal(new BigDecimal("1000.00")).build()))
                .build();

        CustomerOrder cancelled = CustomerOrder.builder()
                .id(2L).orderNumber("ORD-2").buyerId(4L).buyerName("Priya").farmerId(2L).farmerName("Ramesh")
                .status("CANCELLED").farmerProceeds(new BigDecimal("500.00")).grandTotal(new BigDecimal("550.00"))
                .createdAt(Instant.parse("2026-12-15T10:00:00Z"))
                .items(List.of(OrderItem.builder().productId(11L).productName("Chilli").unit("kg")
                        .quantity(new BigDecimal("5")).lineTotal(new BigDecimal("500.00")).build()))
                .build();

        when(orderRepository.findByFarmerIdOrderByCreatedAtDesc(2L)).thenReturn(List.of(delivered, cancelled));

        AuthenticatedUser farmer = new AuthenticatedUser(2L, "ramesh@farm.in", "FARMER", "Ramesh");
        AnalyticsResponse res = analyticsService.computeAnalytics(farmer, AnalyticsFilter.builder()
                .period("MONTHLY")
                .startDate(LocalDate.of(2026, 12, 1))
                .endDate(LocalDate.of(2026, 12, 31))
                .build());

        assertEquals(2, res.getTotalOrders());
        assertEquals(0, new BigDecimal("1000.00").compareTo(res.getTotalAmount()));
        assertEquals(1, res.getProductBreakdown().size());
        assertEquals("Rice", res.getProductBreakdown().get(0).getProductName());
        assertEquals(2, res.getAvailableProducts().size());

        byte[] pdf = pdfGenerator.generatePdf(res, "Ramesh");
        String header = new String(pdf, 0, 8, StandardCharsets.ISO_8859_1);
        assertEquals("%PDF-1.4", header);
        assertTrue(pdf.length > 300);
    }

    @Test
    void buyerAnalytics_computesSupplierBreakdownAndRejectsInvalidDateRange() {
        CustomerOrder order = CustomerOrder.builder()
                .id(3L).orderNumber("ORD-3").buyerId(4L).buyerName("Vikram").farmerId(2L).farmerName("Ramesh")
                .status("CONFIRMED").farmerProceeds(new BigDecimal("2000.00")).grandTotal(new BigDecimal("2200.00"))
                .createdAt(Instant.parse("2026-11-10T10:00:00Z"))
                .items(List.of(OrderItem.builder().productId(10L).productName("Rice").unit("kg")
                        .quantity(new BigDecimal("50")).lineTotal(new BigDecimal("2000.00")).build()))
                .build();

        when(orderRepository.findByBuyerIdOrderByCreatedAtDesc(4L)).thenReturn(List.of(order));
        AuthenticatedUser wholesaler = new AuthenticatedUser(4L, "vikram@trade.in", "WHOLESALER", "Vikram");

        AnalyticsResponse res = analyticsService.computeAnalytics(wholesaler, AnalyticsFilter.builder()
                .period("QUARTERLY").productId(10L).status("CONFIRMED").build());

        assertEquals(1, res.getTotalOrders());
        assertEquals(1, res.getSupplierBreakdown().size());
        assertEquals("2026-Q4", res.getPeriodSeries().get(0).getLabel());

        assertThrows(BusinessException.class, () -> analyticsService.computeAnalytics(wholesaler,
                AnalyticsFilter.builder()
                        .startDate(LocalDate.of(2026, 12, 31))
                        .endDate(LocalDate.of(2026, 12, 1))
                        .build()));
    }

    @Test
    void pdfGenerator_paginatesLargeReportsWithRepeatedHeadersAndPageNumbers() {
        List<CustomerOrder> many = new java.util.ArrayList<>();
        for (int i = 1; i <= 55; i++) {
            many.add(CustomerOrder.builder()
                    .id((long) i).orderNumber("ORD-2026-" + i).buyerId(4L).buyerName("Priya")
                    .farmerId(2L).farmerName("Ramesh").status("DELIVERED")
                    .farmerProceeds(new BigDecimal("1000.00")).grandTotal(new BigDecimal("1100.00"))
                    .createdAt(Instant.parse("2026-12-10T10:00:00Z"))
                    .items(List.of(OrderItem.builder().productId(10L).productName("Organic Rice").unit("kg")
                            .quantity(new BigDecimal("20")).lineTotal(new BigDecimal("1000.00")).build()))
                    .build());
        }
        when(orderRepository.findByFarmerIdOrderByCreatedAtDesc(2L)).thenReturn(many);
        AuthenticatedUser farmer = new AuthenticatedUser(2L, "ramesh@farm.in", "FARMER", "Ramesh");
        AnalyticsResponse res = analyticsService.computeAnalytics(farmer, AnalyticsFilter.builder().period("MONTHLY").build());

        byte[] pdf = pdfGenerator.generatePdf(res, "Ramesh", "ramesh@farm.in");
        String raw = new String(pdf, StandardCharsets.ISO_8859_1);
        assertTrue(raw.startsWith("%PDF-1.4"));
        assertTrue(raw.contains("AgriBharat"));
        assertTrue(raw.contains("Page 1 of "));
        assertTrue(raw.contains("Page 2 of "));
        assertTrue(raw.contains("Continued"));
        assertTrue(raw.contains("INR 55,000.00"));
        assertTrue(raw.trim().endsWith("%%EOF"));
    }
}
