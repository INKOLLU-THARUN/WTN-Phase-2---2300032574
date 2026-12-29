package com.agrimarket.inventory.controller;

import com.agrimarket.common.dto.ApiResponse;
import com.agrimarket.common.security.AuthenticatedUser;
import com.agrimarket.inventory.dto.InventoryDtos.ReserveStockRequest;
import com.agrimarket.inventory.dto.InventoryDtos.StockUpsertRequest;
import com.agrimarket.inventory.entity.ProductStock;
import com.agrimarket.inventory.entity.StockReservation;
import com.agrimarket.inventory.service.InventoryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@Tag(name = "Inventory", description = "Concurrency-safe stock management, reservation, deduction, and release")
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/product/{productId}")
    public ApiResponse<ProductStock> getProductStock(@PathVariable Long productId) {
        return ApiResponse.ok(inventoryService.getByProductId(productId));
    }

    @GetMapping("/farmer/my-stock")
    @PreAuthorize("hasRole('FARMER')")
    public ApiResponse<List<ProductStock>> myStock(@AuthenticationPrincipal AuthenticatedUser user) {
        return ApiResponse.ok(inventoryService.getFarmerInventory(user.getUserId()));
    }

    @PutMapping("/farmer/stock")
    @PreAuthorize("hasRole('FARMER')")
    public ApiResponse<ProductStock> updateFarmerStock(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody StockUpsertRequest request) {
        return ApiResponse.ok("Stock updated", inventoryService.upsertFarmerStock(user.getUserId(), request));
    }

    @PostMapping("/reserve")
    public ApiResponse<List<StockReservation>> reserve(@Valid @RequestBody ReserveStockRequest request) {
        return ApiResponse.ok("Stock reserved", inventoryService.reserveStock(request));
    }

    @PostMapping("/confirm/{orderId}")
    public ApiResponse<Void> confirm(@PathVariable Long orderId) {
        inventoryService.confirmReservation(orderId);
        return ApiResponse.ok("Stock deduction confirmed", null);
    }

    @PostMapping("/release/{orderId}")
    public ApiResponse<Void> release(
            @PathVariable Long orderId,
            @RequestParam(defaultValue = "ORDER_CANCELLED") String reason) {
        inventoryService.releaseReservation(orderId, reason);
        return ApiResponse.ok("Reserved stock released", null);
    }
}
