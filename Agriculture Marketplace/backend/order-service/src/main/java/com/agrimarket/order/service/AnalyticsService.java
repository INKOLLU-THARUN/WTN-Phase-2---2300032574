package com.agrimarket.order.service;

import com.agrimarket.common.exception.BusinessException;
import com.agrimarket.common.security.AuthenticatedUser;
import com.agrimarket.order.entity.CustomerOrder;
import com.agrimarket.order.entity.OrderItem;
import com.agrimarket.order.repository.CustomerOrderRepository;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");
    private static final Set<String> EXCLUDED_FROM_REVENUE = Set.of("CANCELLED", "PAYMENT_FAILED");

    private final CustomerOrderRepository orderRepository;

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class AnalyticsFilter {
        private String period; // MONTHLY, QUARTERLY, YEARLY
        private LocalDate startDate;
        private LocalDate endDate;
        private Long productId;
        private String status;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class PeriodMetric {
        private String label;
        private BigDecimal amount;
        private BigDecimal quantity;
        private long orderCount;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ProductMetric {
        private Long productId;
        private String productName;
        private String unit;
        private BigDecimal quantity;
        private BigDecimal amount;
        private long orderCount;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class SupplierMetric {
        private Long farmerId;
        private String farmerName;
        private BigDecimal amount;
        private BigDecimal quantity;
        private long orderCount;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class OrderSummaryRow {
        private Long orderId;
        private String orderNumber;
        private Instant createdAt;
        private String status;
        private String counterpartyName;
        private BigDecimal totalQuantity;
        private BigDecimal amount;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ProductOption {
        private Long productId;
        private String productName;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class AnalyticsResponse {
        private String role;
        private String period;
        private String startDate;
        private String endDate;
        private Long productId;
        private String status;
        private String generatedAt;
        private BigDecimal totalAmount;
        private long totalOrders;
        private BigDecimal totalQuantity;
        private BigDecimal averageOrderValue;
        private Map<String, Long> statusBreakdown;
        private List<PeriodMetric> periodSeries;
        private List<ProductMetric> productBreakdown;
        private List<SupplierMetric> supplierBreakdown;
        private List<OrderSummaryRow> orderHistory;
        private List<ProductOption> availableProducts;
    }

    public AnalyticsResponse computeAnalytics(AuthenticatedUser user, AnalyticsFilter filter) {
        if (user == null) {
            throw new BusinessException("Authentication required", HttpStatus.UNAUTHORIZED, "UNAUTHORIZED");
        }
        if (filter.getStartDate() != null && filter.getEndDate() != null
                && filter.getStartDate().isAfter(filter.getEndDate())) {
            throw new BusinessException("Start date cannot be after end date",
                    HttpStatus.BAD_REQUEST, "INVALID_DATE_RANGE");
        }

        String period = normalizePeriod(filter.getPeriod());
        String role = user.getRole();
        boolean isFarmer = "FARMER".equals(role);
        boolean isAdmin = "ADMIN".equals(role);

        List<CustomerOrder> baseOrders = isAdmin
                ? orderRepository.findAll()
                : isFarmer
                    ? orderRepository.findByFarmerIdOrderByCreatedAtDesc(user.getUserId())
                    : orderRepository.findByBuyerIdOrderByCreatedAtDesc(user.getUserId());

        // Populate available products strictly from user's own orders
        Map<Long, String> productOptionsMap = new LinkedHashMap<>();
        for (CustomerOrder o : baseOrders) {
            for (OrderItem i : o.getItems()) {
                productOptionsMap.putIfAbsent(i.getProductId(), i.getProductName());
            }
        }
        List<ProductOption> availableProducts = productOptionsMap.entrySet().stream()
                .map(e -> ProductOption.builder().productId(e.getKey()).productName(e.getValue()).build())
                .toList();

        // Apply filters
        List<CustomerOrder> filtered = baseOrders.stream()
                .filter(o -> matchesDateRange(o, filter.getStartDate(), filter.getEndDate()))
                .filter(o -> matchesStatus(o, filter.getStatus()))
                .filter(o -> matchesProduct(o, filter.getProductId()))
                .toList();

        Map<String, Long> statusBreakdown = new LinkedHashMap<>();
        Map<String, PeriodMetric> periodMap = new TreeMap<>();
        Map<Long, ProductMetric> productMap = new LinkedHashMap<>();
        Map<Long, SupplierMetric> supplierMap = new LinkedHashMap<>();
        List<OrderSummaryRow> orderHistory = new ArrayList<>();

        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal totalQuantity = BigDecimal.ZERO;
        long countedForTotals = 0;

        for (CustomerOrder o : filtered) {
            String status = o.getStatus() == null ? "UNKNOWN" : o.getStatus();
            statusBreakdown.merge(status, 1L, Long::sum);

            List<OrderItem> relevantItems = o.getItems().stream()
                    .filter(i -> filter.getProductId() == null || filter.getProductId().equals(i.getProductId()))
                    .toList();

            BigDecimal orderQty = relevantItems.stream()
                    .map(OrderItem::getQuantity)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal orderAmount;
            if (filter.getProductId() != null) {
                orderAmount = relevantItems.stream()
                        .map(OrderItem::getLineTotal)
                        .filter(Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
            } else {
                orderAmount = isFarmer
                        ? safe(o.getFarmerProceeds())
                        : safe(o.getGrandTotal());
            }

            boolean includeInMoney = !EXCLUDED_FROM_REVENUE.contains(status);
            if (includeInMoney) {
                totalAmount = totalAmount.add(orderAmount);
                totalQuantity = totalQuantity.add(orderQty);
                countedForTotals++;

                String bucket = formatPeriodBucket(o.getCreatedAt(), period);
                PeriodMetric pm = periodMap.computeIfAbsent(bucket, k -> PeriodMetric.builder()
                        .label(k).amount(BigDecimal.ZERO).quantity(BigDecimal.ZERO).orderCount(0).build());
                pm.setAmount(pm.getAmount().add(orderAmount));
                pm.setQuantity(pm.getQuantity().add(orderQty));
                pm.setOrderCount(pm.getOrderCount() + 1);

                for (OrderItem item : relevantItems) {
                    ProductMetric prod = productMap.computeIfAbsent(item.getProductId(), id -> ProductMetric.builder()
                            .productId(id)
                            .productName(item.getProductName())
                            .unit(item.getUnit())
                            .quantity(BigDecimal.ZERO)
                            .amount(BigDecimal.ZERO)
                            .orderCount(0)
                            .build());
                    prod.setQuantity(prod.getQuantity().add(safe(item.getQuantity())));
                    prod.setAmount(prod.getAmount().add(safe(item.getLineTotal())));
                    prod.setOrderCount(prod.getOrderCount() + 1);
                }

                if (!isFarmer) {
                    SupplierMetric sm = supplierMap.computeIfAbsent(o.getFarmerId(), id -> SupplierMetric.builder()
                            .farmerId(id)
                            .farmerName(o.getFarmerName())
                            .amount(BigDecimal.ZERO)
                            .quantity(BigDecimal.ZERO)
                            .orderCount(0)
                            .build());
                    sm.setAmount(sm.getAmount().add(orderAmount));
                    sm.setQuantity(sm.getQuantity().add(orderQty));
                    sm.setOrderCount(sm.getOrderCount() + 1);
                }
            }

            orderHistory.add(OrderSummaryRow.builder()
                    .orderId(o.getId())
                    .orderNumber(o.getOrderNumber())
                    .createdAt(o.getCreatedAt())
                    .status(status)
                    .counterpartyName(isFarmer ? o.getBuyerName() : o.getFarmerName())
                    .totalQuantity(orderQty)
                    .amount(orderAmount)
                    .build());
        }

        BigDecimal avgOrderValue = countedForTotals == 0
                ? BigDecimal.ZERO
                : totalAmount.divide(BigDecimal.valueOf(countedForTotals), 2, RoundingMode.HALF_UP);

        List<ProductMetric> sortedProducts = productMap.values().stream()
                .sorted(Comparator.comparing(ProductMetric::getAmount).reversed())
                .collect(Collectors.toList());

        List<SupplierMetric> sortedSuppliers = supplierMap.values().stream()
                .sorted(Comparator.comparing(SupplierMetric::getAmount).reversed())
                .collect(Collectors.toList());

        return AnalyticsResponse.builder()
                .role(role)
                .period(period)
                .startDate(filter.getStartDate() != null ? filter.getStartDate().toString() : null)
                .endDate(filter.getEndDate() != null ? filter.getEndDate().toString() : null)
                .productId(filter.getProductId())
                .status(filter.getStatus() != null && !filter.getStatus().isBlank() ? filter.getStatus().toUpperCase(Locale.ROOT) : null)
                .generatedAt(Instant.now().toString())
                .totalAmount(totalAmount.setScale(2, RoundingMode.HALF_UP))
                .totalOrders(filtered.size())
                .totalQuantity(totalQuantity.setScale(2, RoundingMode.HALF_UP))
                .averageOrderValue(avgOrderValue)
                .statusBreakdown(statusBreakdown)
                .periodSeries(new ArrayList<>(periodMap.values()))
                .productBreakdown(sortedProducts)
                .supplierBreakdown(sortedSuppliers)
                .orderHistory(orderHistory)
                .availableProducts(availableProducts)
                .build();
    }

    private String normalizePeriod(String period) {
        if (period == null || period.isBlank()) return "MONTHLY";
        String upper = period.trim().toUpperCase(Locale.ROOT);
        return switch (upper) {
            case "QUARTERLY", "YEARLY" -> upper;
            default -> "MONTHLY";
        };
    }

    private boolean matchesDateRange(CustomerOrder order, LocalDate start, LocalDate end) {
        if (start == null && end == null) return true;
        Instant ts = order.getCreatedAt();
        if (ts == null) return false;
        LocalDate d = ts.atZone(IST).toLocalDate();
        if (start != null && d.isBefore(start)) return false;
        if (end != null && d.isAfter(end)) return false;
        return true;
    }

    private boolean matchesStatus(CustomerOrder order, String status) {
        if (status == null || status.isBlank() || "ALL".equalsIgnoreCase(status)) return true;
        return status.trim().equalsIgnoreCase(order.getStatus());
    }

    private boolean matchesProduct(CustomerOrder order, Long productId) {
        if (productId == null) return true;
        return order.getItems().stream().anyMatch(i -> productId.equals(i.getProductId()));
    }

    private String formatPeriodBucket(Instant instant, String period) {
        LocalDate d = (instant != null ? instant : Instant.now()).atZone(IST).toLocalDate();
        return switch (period) {
            case "YEARLY" -> String.valueOf(d.getYear());
            case "QUARTERLY" -> d.getYear() + "-Q" + (((d.getMonthValue() - 1) / 3) + 1);
            default -> d.format(DateTimeFormatter.ofPattern("yyyy-MM"));
        };
    }

    private BigDecimal safe(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
