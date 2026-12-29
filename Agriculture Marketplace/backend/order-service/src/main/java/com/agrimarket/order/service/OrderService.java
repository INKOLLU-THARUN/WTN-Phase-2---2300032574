package com.agrimarket.order.service;

import com.agrimarket.common.events.KafkaTopics;
import com.agrimarket.common.events.MarketplaceEvents.LogisticsEvent;
import com.agrimarket.common.events.MarketplaceEvents.OrderEvent;
import com.agrimarket.common.events.MarketplaceEvents.PaymentEvent;
import com.agrimarket.common.exception.BusinessException;
import com.agrimarket.common.exception.ResourceNotFoundException;
import com.agrimarket.common.security.AuthenticatedUser;
import com.agrimarket.common.security.InternalServiceAuthFilter;
import com.agrimarket.order.dto.OrderDtos.*;
import com.agrimarket.order.entity.CartItem;
import com.agrimarket.order.entity.CustomerOrder;
import com.agrimarket.order.entity.OrderItem;
import com.agrimarket.order.entity.OrderStatusHistory;
import com.agrimarket.order.entity.ShoppingCart;
import com.agrimarket.order.repository.CustomerOrderRepository;
import com.agrimarket.order.repository.OrderStatusHistoryRepository;
import com.agrimarket.order.repository.ShoppingCartRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private static final List<String> PRIMARY_STAGE_KEYS = List.of(
            "CONFIRMED", "PACKED", "SHIPPED", "OUT_FOR_DELIVERY", "DELIVERED");

    private static final Set<String> EXCEPTIONAL_STATUSES = Set.of(
            "CANCELLED", "PAYMENT_FAILED", "SHIPMENT_DELAYED", "DELIVERY_FAILED",
            "RETURN_REQUESTED", "RETURN_APPROVED", "RETURNED",
            "REFUND_PROCESSING", "REFUNDED", "PAYMENT_AMOUNT_MISMATCH");

    private static final Map<String, Set<String>> ALLOWED_TRANSITIONS = Map.ofEntries(
            Map.entry("PENDING_PAYMENT", Set.of("CONFIRMED", "PAYMENT_FAILED", "CANCELLED", "PAYMENT_AMOUNT_MISMATCH")),
            Map.entry("CONFIRMED", Set.of("PACKED", "SHIPPED", "CANCELLED")),
            Map.entry("PACKED", Set.of("SHIPPED", "CANCELLED")),
            Map.entry("SHIPPED", Set.of("OUT_FOR_DELIVERY", "SHIPMENT_DELAYED", "DELIVERED")),
            Map.entry("IN_TRANSIT", Set.of("OUT_FOR_DELIVERY", "SHIPMENT_DELAYED", "DELIVERED")),
            Map.entry("SHIPMENT_DELAYED", Set.of("SHIPPED", "OUT_FOR_DELIVERY", "DELIVERED", "CANCELLED")),
            Map.entry("OUT_FOR_DELIVERY", Set.of("DELIVERED", "DELIVERY_FAILED")),
            Map.entry("DELIVERY_FAILED", Set.of("OUT_FOR_DELIVERY", "CANCELLED", "RETURNED")),
            Map.entry("DELIVERED", Set.of("RETURN_REQUESTED")),
            Map.entry("RETURN_REQUESTED", Set.of("RETURN_APPROVED", "DELIVERED")),
            Map.entry("RETURN_APPROVED", Set.of("RETURNED")),
            Map.entry("RETURNED", Set.of("REFUND_PROCESSING")),
            Map.entry("REFUND_PROCESSING", Set.of("REFUNDED"))
    );

    private static final Set<String> FARMER_ALLOWED_TARGETS = Set.of("PACKED", "SHIPPED");
    private static final Set<String> BUYER_ALLOWED_TARGETS = Set.of("RETURN_REQUESTED", "CANCELLED");

    private final ShoppingCartRepository cartRepository;
    private final CustomerOrderRepository orderRepository;
    private final OrderStatusHistoryRepository historyRepository;
    private final RestClient.Builder restClientBuilder;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${internal.service-token:agri-internal-dev-token-change-in-prod}")
    private String internalServiceToken;

    public ShoppingCart getOrCreateCart(Long buyerId) {
        return cartRepository.findByBuyerId(buyerId)
                .orElseGet(() -> cartRepository.save(ShoppingCart.builder().buyerId(buyerId).build()));
    }

    @Transactional
    public ShoppingCart addToCart(Long buyerId, AddToCartRequest req) {
        ShoppingCart cart = getOrCreateCart(buyerId);
        Optional<CartItem> existing = cart.getItems().stream()
                .filter(i -> i.getProductId().equals(req.getProductId()))
                .findFirst();

        if (existing.isPresent()) {
            existing.get().setQuantity(existing.get().getQuantity().add(req.getQuantity()));
        } else {
            cart.getItems().add(CartItem.builder()
                    .cart(cart)
                    .productId(req.getProductId())
                    .farmerId(req.getFarmerId())
                    .productName(req.getProductName())
                    .originState(req.getOriginState())
                    .unit(req.getUnit())
                    .quantity(req.getQuantity())
                    .imageUrl(req.getImageUrl())
                    .build());
        }
        return cartRepository.save(cart);
    }

    @Transactional
    public ShoppingCart removeCartItem(Long buyerId, Long productId) {
        ShoppingCart cart = getOrCreateCart(buyerId);
        cart.getItems().removeIf(i -> i.getProductId().equals(productId));
        return cartRepository.save(cart);
    }

    @Transactional
    public CustomerOrder placeOrder(AuthenticatedUser buyer, PlaceOrderRequest req) {
        RestClient client = restClientBuilder.build();

        BigDecimal productTotal = BigDecimal.ZERO;
        BigDecimal platformCommission = BigDecimal.ZERO;
        BigDecimal farmerProceeds = BigDecimal.ZERO;
        BigDecimal totalWeightKg = BigDecimal.ZERO;

        Long primaryFarmerId = null;
        String primaryFarmerName = "Farmer";
        String pickupState = "Andhra Pradesh";
        String pickupCity = "Rajahmundry";

        List<OrderItem> orderItems = new ArrayList<>();
        List<Map<String, Object>> reserveItems = new ArrayList<>();

        for (OrderItemRequest itemReq : req.getItems()) {
            Map<String, Object> productData = fetchData(client,
                    "http://product-service/api/products/" + itemReq.getProductId());
            if (productData == null) {
                throw new ResourceNotFoundException("Product not found: " + itemReq.getProductId());
            }

            Long farmerId = ((Number) productData.get("farmerId")).longValue();
            if (primaryFarmerId == null) {
                primaryFarmerId = farmerId;
                primaryFarmerName = String.valueOf(productData.getOrDefault("farmerName", "Farmer"));
                pickupState = String.valueOf(productData.getOrDefault("originState", "Andhra Pradesh"));
                pickupCity = String.valueOf(productData.getOrDefault("originDistrict", pickupState));
            } else if (!primaryFarmerId.equals(farmerId)) {
                throw new BusinessException("Please place separate orders per farmer for direct interstate dispatch");
            }

            Map<String, Object> quoteData = fetchData(client,
                    "http://pricing-service/api/pricing/quote?productId=" + itemReq.getProductId()
                            + "&buyerRole=" + buyer.getRole() + "&quantity=" + itemReq.getQuantity());
            if (quoteData == null) {
                throw new BusinessException("Unable to calculate pricing for product " + itemReq.getProductId());
            }

            BigDecimal lineTotal = toBigDecimal(quoteData.get("grossProductTotal"));
            BigDecimal effectiveUnit = toBigDecimal(quoteData.get("effectiveUnitPrice"));
            BigDecimal comm = toBigDecimal(quoteData.get("platformCommissionAmount"));
            BigDecimal proceeds = toBigDecimal(quoteData.get("farmerGrossProceeds"));

            productTotal = productTotal.add(lineTotal);
            platformCommission = platformCommission.add(comm);
            farmerProceeds = farmerProceeds.add(proceeds);
            totalWeightKg = totalWeightKg.add(itemReq.getQuantity());

            orderItems.add(OrderItem.builder()
                    .productId(itemReq.getProductId())
                    .productName(String.valueOf(productData.get("name")))
                    .unit(String.valueOf(productData.get("unit")))
                    .quantity(itemReq.getQuantity())
                    .unitPrice(effectiveUnit)
                    .lineTotal(lineTotal)
                    .build());

            reserveItems.add(Map.of(
                    "productId", itemReq.getProductId(),
                    "quantity", itemReq.getQuantity()
            ));
        }

        // Fetch authoritative transport quotation from LogisticsService (never hardcoded!)
        List<Map<String, Object>> quotes = fetchListData(client,
                "http://logistics-service/api/logistics/quotes/public",
                Map.of(
                        "pickupState", pickupState,
                        "deliveryState", req.getDeliveryState(),
                        "weightKg", totalWeightKg.max(BigDecimal.ONE),
                        "coldChainRequired", req.isColdChainRequired()
                ));

        Map<String, Object> chosenQuote = quotes.stream()
                .filter(q -> req.getSelectedProviderCode().equalsIgnoreCase(String.valueOf(q.get("providerCode"))))
                .findFirst()
                .orElse(quotes.isEmpty() ? null : quotes.get(0));

        if (chosenQuote == null) {
            throw new BusinessException("No transport quotation available for the selected route");
        }

        BigDecimal transportCharge = toBigDecimal(chosenQuote.get("quotedChargeInr"));
        String providerCode = String.valueOf(chosenQuote.get("providerCode"));
        String providerName = String.valueOf(chosenQuote.get("providerName"));
        BigDecimal grandTotal = productTotal.add(transportCharge).setScale(2, RoundingMode.HALF_UP);

        String orderNumber = "ORD-" + System.currentTimeMillis() + "-" + buyer.getUserId();
        CustomerOrder order = CustomerOrder.builder()
                .orderNumber(orderNumber)
                .buyerId(buyer.getUserId())
                .buyerName(buyer.getFullName() != null ? buyer.getFullName() : buyer.getEmail())
                .buyerRole(buyer.getRole())
                .farmerId(primaryFarmerId)
                .farmerName(primaryFarmerName)
                .productTotal(productTotal)
                .transportCharge(transportCharge)
                .platformCommission(platformCommission)
                .farmerProceeds(farmerProceeds)
                .grandTotal(grandTotal)
                .pickupState(pickupState)
                .pickupCity(pickupCity)
                .deliveryState(req.getDeliveryState())
                .deliveryCity(req.getDeliveryCity())
                .deliveryAddressLine(req.getDeliveryAddressLine())
                .selectedProviderCode(providerCode)
                .selectedProviderName(providerName)
                .totalWeightKg(totalWeightKg)
                .coldChainRequired(req.isColdChainRequired())
                .status("PENDING_PAYMENT")
                .build();

        for (OrderItem oi : orderItems) {
            oi.setOrder(order);
            order.getItems().add(oi);
        }

        order = orderRepository.save(order);
        recordHistory(order.getId(), null, "PENDING_PAYMENT", buyer.getUserId(),
                buyer.getFullName(), buyer.getRole(), "AUTOMATIC", "Order created, awaiting payment confirmation");

        // Reserve stock synchronously in InventoryService with compensation on failure
        try {
            client.post()
                    .uri("http://inventory-service/api/inventory/reserve")
                    .header(InternalServiceAuthFilter.HEADER_NAME, internalServiceToken)
                    .body(Map.of("orderId", order.getId(), "items", reserveItems))
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception ex) {
            order.setStatus("CANCELLED");
            orderRepository.save(order);
            recordHistory(order.getId(), "PENDING_PAYMENT", "CANCELLED", null, "System", "SYSTEM", "AUTOMATIC",
                    "Cancelled due to stock reservation failure");
            throw new BusinessException("Stock reservation failed: " + ex.getMessage(), HttpStatus.CONFLICT, "STOCK_RESERVATION_FAILED");
        }

        // Clear ordered items from buyer's cart
        ShoppingCart cart = getOrCreateCart(buyer.getUserId());
        Set<Long> orderedProductIds = new HashSet<>();
        req.getItems().forEach(i -> orderedProductIds.add(i.getProductId()));
        cart.getItems().removeIf(ci -> orderedProductIds.contains(ci.getProductId()));
        cartRepository.save(cart);

        publishOrderEvent(KafkaTopics.ORDER_PLACED, order);
        return order;
    }

    @Transactional
    public CustomerOrder cancelOrder(Long orderId, AuthenticatedUser user) {
        CustomerOrder order = getOrder(orderId);
        if (!order.getBuyerId().equals(user.getUserId()) && !"ADMIN".equals(user.getRole())) {
            throw new BusinessException("Not authorized to cancel this order", HttpStatus.FORBIDDEN, "FORBIDDEN");
        }
        if ("DELIVERED".equals(order.getStatus()) || "CANCELLED".equals(order.getStatus())) {
            throw new BusinessException("Order cannot be cancelled in status: " + order.getStatus());
        }
        String prev = order.getStatus();
        order.setStatus("CANCELLED");
        order = orderRepository.save(order);
        recordHistory(order.getId(), prev, "CANCELLED", user.getUserId(), user.getFullName(), user.getRole(),
                "MANUAL", "Order cancelled by " + user.getRole());

        try {
            restClientBuilder.build().post()
                    .uri("http://inventory-service/api/inventory/release/" + orderId + "?reason=ORDER_CANCELLED")
                    .header(InternalServiceAuthFilter.HEADER_NAME, internalServiceToken)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception ex) {
            log.warn("Failed to release inventory for cancelled order {}: {}", orderId, ex.getMessage());
        }
        return order;
    }

    @KafkaListener(topics = KafkaTopics.PAYMENT_SUCCESSFUL, groupId = "order-service-group")
    @Transactional
    public void onPaymentSuccessful(PaymentEvent event) {
        orderRepository.findById(event.getOrderId()).ifPresent(order -> {
            if ("CONFIRMED".equals(order.getStatus())
                    || "PACKED".equals(order.getStatus())
                    || "SHIPPED".equals(order.getStatus())
                    || "IN_TRANSIT".equals(order.getStatus())
                    || "OUT_FOR_DELIVERY".equals(order.getStatus())
                    || "DELIVERED".equals(order.getStatus())
                    || "PAYMENT_AMOUNT_MISMATCH".equals(order.getStatus())) {
                return;
            }
            String prev = order.getStatus();
            if (event.getTotalAmount() == null || order.getGrandTotal() == null
                    || event.getTotalAmount().compareTo(order.getGrandTotal()) != 0) {
                log.error("Payment amount mismatch for order {}: expected={}, received={}",
                        order.getId(), order.getGrandTotal(), event.getTotalAmount());
                order.setStatus("PAYMENT_AMOUNT_MISMATCH");
                orderRepository.save(order);
                recordHistory(order.getId(), prev, "PAYMENT_AMOUNT_MISMATCH", null, "PaymentService", "SYSTEM",
                        "AUTOMATIC", "Received payment amount did not match order grand total");
                return;
            }
            order.setStatus("CONFIRMED");
            order = orderRepository.save(order);
            recordHistory(order.getId(), prev, "CONFIRMED", null, "PaymentService", "SYSTEM",
                    "AUTOMATIC", "Payment confirmed — order placed");
            bookLogisticsForConfirmedOrder(order);
        });
    }

    @KafkaListener(topics = KafkaTopics.PAYMENT_FAILED, groupId = "order-service-group")
    @Transactional
    public void onPaymentFailed(PaymentEvent event) {
        orderRepository.findById(event.getOrderId()).ifPresent(order -> {
            String prev = order.getStatus();
            order.setStatus("PAYMENT_FAILED");
            orderRepository.save(order);
            recordHistory(order.getId(), prev, "PAYMENT_FAILED", null, "PaymentService", "SYSTEM",
                    "AUTOMATIC", "Payment failed");
        });
    }

    @KafkaListener(topics = KafkaTopics.DELIVERY_STATUS_UPDATED, groupId = "order-service-group")
    @Transactional
    public void onDeliveryStatusUpdated(LogisticsEvent event) {
        orderRepository.findById(event.getOrderId()).ifPresent(order -> {
            order.setTrackingNumber(event.getTrackingNumber());
            String prev = order.getStatus();
            String next = mapLogisticsStatus(event.getStatus());
            if (next != null && !next.equals(prev)) {
                order.setStatus(next);
                recordHistory(order.getId(), prev, next, null, "LogisticsService", "SYSTEM",
                        "AUTOMATIC", "Logistics update: " + event.getStatus());
            }
            orderRepository.save(order);
        });
    }

    @KafkaListener(topics = KafkaTopics.SHIPMENT_BOOKED, groupId = "order-service-group")
    @Transactional
    public void onShipmentBooked(LogisticsEvent event) {
        orderRepository.findById(event.getOrderId()).ifPresent(order -> {
            order.setTrackingNumber(event.getTrackingNumber());
            orderRepository.save(order);
            recordHistory(order.getId(), order.getStatus(), order.getStatus(), null, "LogisticsService", "SYSTEM",
                    "AUTOMATIC", "Shipment booked with tracking #" + event.getTrackingNumber());
        });
    }

    @Transactional
    public CustomerOrder updateOrderStatus(Long orderId, AuthenticatedUser user, UpdateOrderStatusRequest req) {
        if (user == null) {
            throw new BusinessException("Authentication required", HttpStatus.UNAUTHORIZED, "UNAUTHORIZED");
        }
        CustomerOrder order = getOrder(orderId);
        String target = req.getNewStatus().trim().toUpperCase(Locale.ROOT);
        String current = order.getStatus();
        if (target.equals("IN_TRANSIT")) {
            target = "SHIPPED";
        }
        if (current.equals(target)) {
            throw new BusinessException("Order is already in status: " + current,
                    HttpStatus.BAD_REQUEST, "DUPLICATE_STATUS_TRANSITION");
        }

        boolean isAdmin = "ADMIN".equals(user.getRole());
        boolean isFarmerOwner = "FARMER".equals(user.getRole()) && order.getFarmerId().equals(user.getUserId());
        boolean isBuyerOwner = order.getBuyerId().equals(user.getUserId());

        if (!isAdmin) {
            if (isFarmerOwner) {
                if (!FARMER_ALLOWED_TARGETS.contains(target)) {
                    throw new BusinessException("Farmers can only update orders to PACKED or SHIPPED",
                            HttpStatus.FORBIDDEN, "FORBIDDEN_STATUS_TRANSITION");
                }
            } else if (isBuyerOwner) {
                if (!BUYER_ALLOWED_TARGETS.contains(target)) {
                    throw new BusinessException("Buyers are not authorized to set status: " + target,
                            HttpStatus.FORBIDDEN, "FORBIDDEN_STATUS_TRANSITION");
                }
            } else {
                throw new BusinessException("Not authorized to update this order",
                        HttpStatus.FORBIDDEN, "FORBIDDEN");
            }
        }

        Set<String> allowedNext = ALLOWED_TRANSITIONS.getOrDefault(current, Set.of());
        if (!allowedNext.contains(target)) {
            throw new BusinessException(
                    "Invalid status transition from " + current + " to " + target,
                    HttpStatus.BAD_REQUEST, "INVALID_STATUS_TRANSITION");
        }

        order.setStatus(target);
        order = orderRepository.save(order);
        recordHistory(order.getId(), current, target, user.getUserId(),
                user.getFullName() != null ? user.getFullName() : user.getEmail(),
                user.getRole(), "MANUAL", req.getRemarks());
        return order;
    }

    public List<OrderStatusHistory> getOrderHistory(Long orderId, AuthenticatedUser user) {
        getOrderForUser(orderId, user);
        return historyRepository.findByOrderIdOrderByCreatedAtAscIdAsc(orderId);
    }

    public OrderTrackingResponse getOrderTracking(Long orderId, AuthenticatedUser user) {
        CustomerOrder order = getOrderForUser(orderId, user);
        List<OrderStatusHistory> history = historyRepository.findByOrderIdOrderByCreatedAtAscIdAsc(orderId);
        String effectiveStatus = "IN_TRANSIT".equals(order.getStatus()) ? "SHIPPED" : order.getStatus();
        boolean isExceptional = EXCEPTIONAL_STATUSES.contains(effectiveStatus);

        Map<String, OrderStatusHistory> latestByStage = new HashMap<>();
        for (OrderStatusHistory h : history) {
            String key = "IN_TRANSIT".equals(h.getNewStatus()) ? "SHIPPED" : h.getNewStatus();
            if (PRIMARY_STAGE_KEYS.contains(key)) {
                latestByStage.put(key, h);
            }
        }

        int currentIndex = PRIMARY_STAGE_KEYS.indexOf(effectiveStatus);
        List<TrackingStageDto> stages = new ArrayList<>();
        Map<String, String> labels = Map.of(
                "CONFIRMED", "Order Placed",
                "PACKED", "Order Packed",
                "SHIPPED", "Order Shipped",
                "OUT_FOR_DELIVERY", "Out for Delivery",
                "DELIVERED", "Delivered"
        );
        for (int i = 0; i < PRIMARY_STAGE_KEYS.size(); i++) {
            String key = PRIMARY_STAGE_KEYS.get(i);
            OrderStatusHistory event = latestByStage.get(key);
            boolean completed = event != null || (currentIndex >= 0 && i < currentIndex);
            boolean current = !isExceptional && key.equals(effectiveStatus);
            stages.add(TrackingStageDto.builder()
                    .key(key)
                    .label(labels.get(key))
                    .completed(completed || current)
                    .current(current)
                    .timestamp(event != null ? event.getCreatedAt() : null)
                    .message(event != null ? event.getRemarks() : null)
                    .build());
        }

        return OrderTrackingResponse.builder()
                .order(order)
                .primaryStages(stages)
                .exceptional(isExceptional)
                .exceptionalStatus(isExceptional ? effectiveStatus : null)
                .history(history)
                .build();
    }

    private String mapLogisticsStatus(String logisticsStatus) {
        if (logisticsStatus == null) return null;
        return switch (logisticsStatus.toUpperCase(Locale.ROOT)) {
            case "PICKED_UP", "IN_TRANSIT" -> "SHIPPED";
            case "OUT_FOR_DELIVERY" -> "OUT_FOR_DELIVERY";
            case "DELIVERED" -> "DELIVERED";
            case "DELAYED" -> "SHIPMENT_DELAYED";
            case "FAILED" -> "DELIVERY_FAILED";
            default -> null;
        };
    }

    private void recordHistory(Long orderId, String previousStatus, String newStatus,
                               Long updatedByUserId, String updatedByName, String updatedByRole,
                               String updateSource, String remarks) {
        historyRepository.save(OrderStatusHistory.builder()
                .orderId(orderId)
                .previousStatus(previousStatus)
                .newStatus(newStatus)
                .updatedByUserId(updatedByUserId)
                .updatedByName(updatedByName)
                .updatedByRole(updatedByRole)
                .updateSource(updateSource)
                .remarks(remarks)
                .build());
    }

    private void bookLogisticsForConfirmedOrder(CustomerOrder order) {
        try {
            Map<String, Object> shipment = fetchInternalData(restClientBuilder.build(),
                    "http://logistics-service/api/logistics/book",
                    Map.of(
                            "orderId", order.getId(),
                            "providerCode", order.getSelectedProviderCode(),
                            "pickupState", order.getPickupState(),
                            "pickupCity", order.getPickupCity(),
                            "deliveryState", order.getDeliveryState(),
                            "deliveryCity", order.getDeliveryCity(),
                            "weightKg", order.getTotalWeightKg().max(BigDecimal.ONE),
                            "coldChainRequired", order.isColdChainRequired()
                    ));
            if (shipment != null && shipment.get("trackingNumber") != null) {
                order.setTrackingNumber(String.valueOf(shipment.get("trackingNumber")));
                orderRepository.save(order);
            }
        } catch (Exception ex) {
            log.warn("Could not book logistics synchronously for order {}: {}", order.getId(), ex.getMessage());
        }
    }

    public CustomerOrder getOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
    }

    public CustomerOrder getOrderForUser(Long orderId, AuthenticatedUser user) {
        CustomerOrder order = getOrder(orderId);
        if (user == null) {
            throw new BusinessException("Authentication required", HttpStatus.UNAUTHORIZED, "UNAUTHORIZED");
        }
        boolean isOwner = order.getBuyerId().equals(user.getUserId()) || order.getFarmerId().equals(user.getUserId());
        boolean isAdmin = "ADMIN".equals(user.getRole());
        if (!isOwner && !isAdmin) {
            throw new BusinessException("Not authorized to view this order", HttpStatus.FORBIDDEN, "FORBIDDEN");
        }
        return order;
    }

    public List<CustomerOrder> getBuyerOrders(Long buyerId) {
        return orderRepository.findByBuyerIdOrderByCreatedAtDesc(buyerId);
    }

    public List<CustomerOrder> getFarmerOrders(Long farmerId) {
        return orderRepository.findByFarmerIdOrderByCreatedAtDesc(farmerId);
    }

    public List<CustomerOrder> getAllOrders() {
        return orderRepository.findAll();
    }

    public Map<String, Object> getAdminOrderMetrics() {
        List<CustomerOrder> all = orderRepository.findAll();
        BigDecimal totalGmv = all.stream()
                .filter(o -> !"CANCELLED".equals(o.getStatus()) && !"PAYMENT_FAILED".equals(o.getStatus()))
                .map(CustomerOrder::getGrandTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCommission = all.stream()
                .filter(o -> !"CANCELLED".equals(o.getStatus()) && !"PAYMENT_FAILED".equals(o.getStatus()))
                .map(CustomerOrder::getPlatformCommission)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return Map.of(
                "totalOrders", all.size(),
                "totalRevenue", totalGmv,
                "totalCommissions", totalCommission
        );
    }

    private void publishOrderEvent(String topic, CustomerOrder order) {
        try {
            kafkaTemplate.send(topic, String.valueOf(order.getId()), OrderEvent.builder()
                    .orderId(order.getId())
                    .orderNumber(order.getOrderNumber())
                    .buyerId(order.getBuyerId())
                    .buyerRole(order.getBuyerRole())
                    .farmerId(order.getFarmerId())
                    .productTotal(order.getProductTotal())
                    .transportCharge(order.getTransportCharge())
                    .platformCommission(order.getPlatformCommission())
                    .grandTotal(order.getGrandTotal())
                    .pickupState(order.getPickupState())
                    .pickupCity(order.getPickupCity())
                    .deliveryState(order.getDeliveryState())
                    .deliveryCity(order.getDeliveryCity())
                    .selectedProviderCode(order.getSelectedProviderCode())
                    .totalWeightKg(order.getTotalWeightKg())
                    .status(order.getStatus())
                    .build());
        } catch (Exception ex) {
            log.warn("Failed to publish {} for order {}: {}", topic, order.getId(), ex.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> fetchData(RestClient client, String uri) {
        Map<String, Object> wrapper = client.get().uri(uri)
                .retrieve().body(new ParameterizedTypeReference<>() {});
        return wrapper == null ? null : (Map<String, Object>) wrapper.get("data");
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> fetchData(RestClient client, String uri, Object body) {
        Map<String, Object> wrapper = client.post().uri(uri).body(body)
                .retrieve().body(new ParameterizedTypeReference<>() {});
        return wrapper == null ? null : (Map<String, Object>) wrapper.get("data");
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> fetchInternalData(RestClient client, String uri, Object body) {
        Map<String, Object> wrapper = client.post().uri(uri)
                .header(InternalServiceAuthFilter.HEADER_NAME, internalServiceToken)
                .body(body)
                .retrieve().body(new ParameterizedTypeReference<>() {});
        return wrapper == null ? null : (Map<String, Object>) wrapper.get("data");
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> fetchListData(RestClient client, String uri, Object body) {
        Map<String, Object> wrapper = client.post().uri(uri).body(body)
                .retrieve().body(new ParameterizedTypeReference<>() {});
        if (wrapper == null || wrapper.get("data") == null) return List.of();
        return (List<Map<String, Object>>) wrapper.get("data");
    }

    private BigDecimal toBigDecimal(Object val) {
        if (val == null) return BigDecimal.ZERO;
        return new BigDecimal(String.valueOf(val));
    }
}
