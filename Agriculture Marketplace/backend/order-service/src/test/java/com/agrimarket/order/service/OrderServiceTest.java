package com.agrimarket.order.service;

import com.agrimarket.common.events.MarketplaceEvents.PaymentEvent;
import com.agrimarket.common.exception.BusinessException;
import com.agrimarket.common.security.AuthenticatedUser;
import com.agrimarket.order.dto.OrderDtos.AddToCartRequest;
import com.agrimarket.order.dto.OrderDtos.OrderTrackingResponse;
import com.agrimarket.order.dto.OrderDtos.UpdateOrderStatusRequest;
import com.agrimarket.order.entity.CustomerOrder;
import com.agrimarket.order.entity.OrderStatusHistory;
import com.agrimarket.order.entity.ShoppingCart;
import com.agrimarket.order.repository.CustomerOrderRepository;
import com.agrimarket.order.repository.OrderStatusHistoryRepository;
import com.agrimarket.order.repository.ShoppingCartRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock private ShoppingCartRepository cartRepository;
    @Mock private CustomerOrderRepository orderRepository;
    @Mock private OrderStatusHistoryRepository historyRepository;
    @Mock private RestClient.Builder restClientBuilder;
    @Mock private KafkaTemplate<String, Object> kafkaTemplate;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(cartRepository, orderRepository, historyRepository, restClientBuilder, kafkaTemplate);
    }

    @Test
    void addToCart_shouldAggregateExistingProductQuantity() {
        ShoppingCart cart = ShoppingCart.builder().id(1L).buyerId(4L).build();
        when(cartRepository.findByBuyerId(4L)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        AddToCartRequest req = AddToCartRequest.builder()
                .productId(1L).farmerId(2L).productName("Organic Rice")
                .originState("Andhra Pradesh").unit("kg").quantity(BigDecimal.valueOf(200)).build();

        orderService.addToCart(4L, req);
        orderService.addToCart(4L, req);

        assertEquals(1, cart.getItems().size());
        assertEquals(0, BigDecimal.valueOf(400).compareTo(cart.getItems().get(0).getQuantity()));
    }

    @Test
    void onPaymentFailed_shouldMarkOrderPaymentFailed() {
        CustomerOrder order = CustomerOrder.builder().id(9L).status("PENDING_PAYMENT").build();
        when(orderRepository.findById(9L)).thenReturn(Optional.of(order));

        orderService.onPaymentFailed(PaymentEvent.builder().orderId(9L).failureReason("UPI Declined").build());
        assertEquals("PAYMENT_FAILED", order.getStatus());
        verify(orderRepository).save(order);
    }

    @Test
    void getOrderForUser_shouldEnforceOwnershipAndAllowAdmin() {
        CustomerOrder order = CustomerOrder.builder().id(20L).buyerId(4L).farmerId(2L).status("CONFIRMED").build();
        when(orderRepository.findById(20L)).thenReturn(Optional.of(order));

        assertEquals(order, orderService.getOrderForUser(20L, new AuthenticatedUser(4L, "b@x.com", "WHOLESALER", "Buyer")));
        assertEquals(order, orderService.getOrderForUser(20L, new AuthenticatedUser(2L, "f@x.com", "FARMER", "Farmer")));
        assertEquals(order, orderService.getOrderForUser(20L, new AuthenticatedUser(1L, "a@x.com", "ADMIN", "Admin")));

        var ex = assertThrows(com.agrimarket.common.exception.BusinessException.class,
                () -> orderService.getOrderForUser(20L, new AuthenticatedUser(99L, "x@x.com", "CUSTOMER", "Intruder")));
        assertEquals("FORBIDDEN", ex.getErrorCode());
    }

    @Test
    void onPaymentSuccessful_shouldRejectMismatchedAmountAndStayIdempotent() {
        CustomerOrder order = CustomerOrder.builder()
                .id(30L).status("PENDING_PAYMENT").grandTotal(new BigDecimal("1500.00")).build();
        when(orderRepository.findById(30L)).thenReturn(Optional.of(order));

        orderService.onPaymentSuccessful(PaymentEvent.builder()
                .orderId(30L).totalAmount(new BigDecimal("1499.00")).build());
        assertEquals("PAYMENT_AMOUNT_MISMATCH", order.getStatus());
        verify(orderRepository, times(1)).save(order);

        // Duplicate callback after mismatch must not re-save
        orderService.onPaymentSuccessful(PaymentEvent.builder()
                .orderId(30L).totalAmount(new BigDecimal("1500.00")).build());
        verify(orderRepository, times(1)).save(order);
    }

    @Test
    void updateOrderStatus_farmerCanPackAndShipOnlyAndHistoryIsRecorded() {
        CustomerOrder order = CustomerOrder.builder()
                .id(40L).buyerId(4L).farmerId(2L).status("CONFIRMED").build();
        AuthenticatedUser farmer = new AuthenticatedUser(2L, "f@x.com", "FARMER", "Ramesh");
        when(orderRepository.findById(40L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(CustomerOrder.class))).thenAnswer(inv -> inv.getArgument(0));

        orderService.updateOrderStatus(40L, farmer, new UpdateOrderStatusRequest("PACKED", "Packed in jute sacks"));
        assertEquals("PACKED", order.getStatus());

        orderService.updateOrderStatus(40L, farmer, new UpdateOrderStatusRequest("SHIPPED", "Handed over to carrier"));
        assertEquals("SHIPPED", order.getStatus());

        // Farmer must NOT update to DELIVERED
        BusinessException forbidden = assertThrows(BusinessException.class,
                () -> orderService.updateOrderStatus(40L, farmer, new UpdateOrderStatusRequest("DELIVERED", "Fake")));
        assertEquals("FORBIDDEN_STATUS_TRANSITION", forbidden.getErrorCode());

        // Duplicate transition rejected
        BusinessException dup = assertThrows(BusinessException.class,
                () -> orderService.updateOrderStatus(40L, farmer, new UpdateOrderStatusRequest("SHIPPED", "Again")));
        assertEquals("DUPLICATE_STATUS_TRANSITION", dup.getErrorCode());

        verify(historyRepository, times(2)).save(any(OrderStatusHistory.class));
    }

    @Test
    void updateOrderStatus_rejectsInvalidTransitionAndUnauthorizedUsers() {
        CustomerOrder order = CustomerOrder.builder()
                .id(41L).buyerId(4L).farmerId(2L).status("CONFIRMED").build();
        AuthenticatedUser admin = new AuthenticatedUser(1L, "a@x.com", "ADMIN", "Admin");
        AuthenticatedUser intruder = new AuthenticatedUser(99L, "x@x.com", "FARMER", "Intruder");
        when(orderRepository.findById(41L)).thenReturn(Optional.of(order));

        BusinessException unauthorized = assertThrows(BusinessException.class,
                () -> orderService.updateOrderStatus(41L, intruder, new UpdateOrderStatusRequest("PACKED", "Nope")));
        assertEquals("FORBIDDEN", unauthorized.getErrorCode());

        BusinessException invalid = assertThrows(BusinessException.class,
                () -> orderService.updateOrderStatus(41L, admin, new UpdateOrderStatusRequest("DELIVERED", "Skip steps")));
        assertEquals("INVALID_STATUS_TRANSITION", invalid.getErrorCode());
    }

    @Test
    void getOrderTracking_buildsFivePrimaryStagesAndFlagsExceptionalStatus() {
        CustomerOrder order = CustomerOrder.builder()
                .id(50L).buyerId(4L).farmerId(2L).status("PACKED").build();
        AuthenticatedUser buyer = new AuthenticatedUser(4L, "b@x.com", "CUSTOMER", "Priya");
        when(orderRepository.findById(50L)).thenReturn(Optional.of(order));
        when(historyRepository.findByOrderIdOrderByCreatedAtAscIdAsc(50L)).thenReturn(List.of(
                OrderStatusHistory.builder().orderId(50L).newStatus("CONFIRMED").remarks("Payment confirmed").createdAt(Instant.now()).build(),
                OrderStatusHistory.builder().orderId(50L).newStatus("PACKED").remarks("Packed cleanly").createdAt(Instant.now()).build()
        ));

        OrderTrackingResponse tracking = orderService.getOrderTracking(50L, buyer);
        assertEquals(5, tracking.getPrimaryStages().size());
        assertFalse(tracking.isExceptional());
        assertTrue(tracking.getPrimaryStages().get(0).isCompleted());
        assertTrue(tracking.getPrimaryStages().get(1).isCurrent());
        assertFalse(tracking.getPrimaryStages().get(2).isCompleted());

        order.setStatus("SHIPMENT_DELAYED");
        OrderTrackingResponse delayed = orderService.getOrderTracking(50L, buyer);
        assertTrue(delayed.isExceptional());
        assertEquals("SHIPMENT_DELAYED", delayed.getExceptionalStatus());
    }
}
