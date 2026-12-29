package com.agrimarket.logistics.controller;

import com.agrimarket.common.dto.ApiResponse;
import com.agrimarket.logistics.dto.LogisticsDtos.*;
import com.agrimarket.logistics.entity.ShipmentBooking;
import com.agrimarket.logistics.entity.TransportProvider;
import com.agrimarket.logistics.entity.TransportQuotation;
import com.agrimarket.logistics.service.LogisticsService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/logistics")
@RequiredArgsConstructor
@Tag(name = "Logistics", description = "Interstate Indian agricultural freight quotations, bookings, and shipment tracking")
public class LogisticsController {

    private final LogisticsService logisticsService;

    @GetMapping("/providers")
    public ApiResponse<List<TransportProvider>> getProviders() {
        return ApiResponse.ok(logisticsService.getActiveProviders());
    }

    @PostMapping("/quotes/public")
    public ApiResponse<List<TransportQuotation>> getPublicQuotes(@Valid @RequestBody QuoteRequest request) {
        return ApiResponse.ok(logisticsService.calculateQuotations(request));
    }

    @PostMapping("/book")
    public ApiResponse<ShipmentBooking> bookShipment(@Valid @RequestBody BookShipmentRequest request) {
        return ApiResponse.ok("Shipment booked", logisticsService.bookShipment(request));
    }

    @GetMapping("/track/order/{orderId}")
    public ApiResponse<ShipmentBooking> trackByOrder(@PathVariable Long orderId) {
        return ApiResponse.ok(logisticsService.trackByOrderId(orderId));
    }

    @GetMapping("/track/number/{trackingNumber}")
    public ApiResponse<ShipmentBooking> trackByNumber(@PathVariable String trackingNumber) {
        return ApiResponse.ok(logisticsService.trackByNumber(trackingNumber));
    }

    @PatchMapping("/shipments/{orderId}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'FARMER')")
    public ApiResponse<ShipmentBooking> updateStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody TrackingUpdateRequest request) {
        return ApiResponse.ok("Delivery tracking updated", logisticsService.updateDeliveryStatus(orderId, request));
    }

    @PostMapping("/shipments/{orderId}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'FARMER', 'INTERNAL_SERVICE')")
    public ApiResponse<ShipmentBooking> cancelShipment(
            @PathVariable Long orderId,
            @RequestParam(defaultValue = "Order cancelled") String reason) {
        return ApiResponse.ok("Shipment cancelled", logisticsService.cancelShipment(orderId, reason));
    }

    @GetMapping("/admin/shipments")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<ShipmentBooking>> allShipments() {
        return ApiResponse.ok(logisticsService.getAllShipments());
    }
}
