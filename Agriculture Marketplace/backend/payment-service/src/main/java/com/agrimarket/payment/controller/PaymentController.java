package com.agrimarket.payment.controller;

import com.agrimarket.common.dto.ApiResponse;
import com.agrimarket.common.security.AuthenticatedUser;
import com.agrimarket.payment.dto.PaymentDtos.*;
import com.agrimarket.payment.entity.PaymentTransaction;
import com.agrimarket.payment.entity.RefundRecord;
import com.agrimarket.payment.service.PaymentService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Razorpay Route / Cashfree Easy Split sandbox integration, webhook verification, and settlements")
public class PaymentController {

    private final PaymentService paymentService;
    private final ObjectMapper objectMapper;

    @PostMapping("/initiate")
    public ApiResponse<PaymentTransaction> initiate(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody InitiatePaymentRequest request) {
        return ApiResponse.ok("Payment initiated", paymentService.initiatePayment(user, request));
    }

    @PostMapping("/verify")
    public ApiResponse<PaymentTransaction> verify(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody VerifyPaymentRequest request) {
        PaymentTransaction tx = paymentService.verifyPayment(user, request);
        String msg = "SUCCESS".equals(tx.getStatus()) ? "Payment verified and confirmed" : "Payment failed";
        return ApiResponse.ok(msg, tx);
    }

    @PostMapping("/webhook/gateway")
    public ApiResponse<PaymentTransaction> webhook(
            @RequestBody String rawPayload,
            @RequestHeader(value = "X-Razorpay-Signature", required = false) String rzpSignature,
            @RequestHeader(value = "x-webhook-signature", required = false) String cfSignature) throws Exception {
        String sig = rzpSignature != null ? rzpSignature : cfSignature;
        Map<String, Object> payload = objectMapper.readValue(rawPayload, new TypeReference<>() {});
        return ApiResponse.ok("Webhook processed", paymentService.processWebhook(rawPayload, sig, payload));
    }

    @GetMapping("/my-history")
    public ApiResponse<List<PaymentTransaction>> myHistory(@AuthenticationPrincipal AuthenticatedUser user) {
        return ApiResponse.ok(paymentService.getBuyerPayments(user.getUserId()));
    }

    @GetMapping("/farmer/settlements")
    @PreAuthorize("hasRole('FARMER')")
    public ApiResponse<List<PaymentTransaction>> farmerSettlements(@AuthenticationPrincipal AuthenticatedUser user) {
        return ApiResponse.ok(paymentService.getFarmerSettlements(user.getUserId()));
    }

    @PostMapping("/admin/refund")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<RefundRecord> refund(@Valid @RequestBody RefundRequest request) {
        return ApiResponse.ok("Refund processed", paymentService.issueRefund(request));
    }

    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<PaymentTransaction>> allPayments() {
        return ApiResponse.ok(paymentService.getAllPayments());
    }
}
