package com.agrimarket.order.controller;

import com.agrimarket.common.dto.ApiResponse;
import com.agrimarket.common.security.AuthenticatedUser;
import com.agrimarket.order.dto.OrderDtos.AddToCartRequest;
import com.agrimarket.order.dto.OrderDtos.OrderTrackingResponse;
import com.agrimarket.order.dto.OrderDtos.PlaceOrderRequest;
import com.agrimarket.order.dto.OrderDtos.UpdateOrderStatusRequest;
import com.agrimarket.order.entity.CustomerOrder;
import com.agrimarket.order.entity.OrderStatusHistory;
import com.agrimarket.order.entity.ShoppingCart;
import com.agrimarket.order.service.OrderService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@Tag(name = "Orders & Cart", description = "Shopping cart, order orchestration, and farmer/buyer/admin order views")
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/api/cart")
    public ApiResponse<ShoppingCart> getCart(@AuthenticationPrincipal AuthenticatedUser user) {
        return ApiResponse.ok(orderService.getOrCreateCart(user.getUserId()));
    }

    @PostMapping("/api/cart/items")
    public ApiResponse<ShoppingCart> addToCart(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody AddToCartRequest request) {
        return ApiResponse.ok("Added to cart", orderService.addToCart(user.getUserId(), request));
    }

    @DeleteMapping("/api/cart/items/{productId}")
    public ApiResponse<ShoppingCart> removeCartItem(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long productId) {
        return ApiResponse.ok("Removed from cart", orderService.removeCartItem(user.getUserId(), productId));
    }

    @PostMapping("/api/orders")
    public ResponseEntity<ApiResponse<CustomerOrder>> placeOrder(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody PlaceOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Order placed, awaiting payment", orderService.placeOrder(user, request)));
    }

    @GetMapping("/api/orders/my-orders")
    public ApiResponse<List<CustomerOrder>> myOrders(@AuthenticationPrincipal AuthenticatedUser user) {
        return ApiResponse.ok(orderService.getBuyerOrders(user.getUserId()));
    }

    @GetMapping("/api/orders/farmer/received")
    @PreAuthorize("hasRole('FARMER')")
    public ApiResponse<List<CustomerOrder>> farmerOrders(@AuthenticationPrincipal AuthenticatedUser user) {
        return ApiResponse.ok(orderService.getFarmerOrders(user.getUserId()));
    }

    @GetMapping("/api/orders/{orderId}")
    public ApiResponse<CustomerOrder> getOrder(
            @PathVariable Long orderId,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ApiResponse.ok(orderService.getOrderForUser(orderId, user));
    }

    @PostMapping("/api/orders/{orderId}/cancel")
    public ApiResponse<CustomerOrder> cancelOrder(
            @PathVariable Long orderId,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ApiResponse.ok("Order cancelled", orderService.cancelOrder(orderId, user));
    }

    @GetMapping("/api/orders/{orderId}/tracking")
    public ApiResponse<OrderTrackingResponse> getOrderTracking(
            @PathVariable Long orderId,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ApiResponse.ok(orderService.getOrderTracking(orderId, user));
    }

    @GetMapping("/api/orders/{orderId}/history")
    public ApiResponse<List<OrderStatusHistory>> getOrderHistory(
            @PathVariable Long orderId,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ApiResponse.ok(orderService.getOrderHistory(orderId, user));
    }

    @PatchMapping("/api/orders/{orderId}/status")
    public ApiResponse<CustomerOrder> updateOrderStatus(
            @PathVariable Long orderId,
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody UpdateOrderStatusRequest request) {
        return ApiResponse.ok("Order status updated", orderService.updateOrderStatus(orderId, user, request));
    }

    @GetMapping("/api/orders/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<CustomerOrder>> allOrders() {
        return ApiResponse.ok(orderService.getAllOrders());
    }

    @GetMapping("/api/orders/admin/metrics")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String, Object>> adminMetrics() {
        return ApiResponse.ok(orderService.getAdminOrderMetrics());
    }
}
