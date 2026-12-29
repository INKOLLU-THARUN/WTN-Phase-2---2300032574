package com.agrimarket.payment.service;

import com.agrimarket.common.events.KafkaTopics;
import com.agrimarket.common.events.MarketplaceEvents.PaymentEvent;
import com.agrimarket.common.exception.BusinessException;
import com.agrimarket.common.exception.ResourceNotFoundException;
import com.agrimarket.common.security.AuthenticatedUser;
import com.agrimarket.payment.dto.PaymentDtos.*;
import com.agrimarket.payment.entity.PaymentTransaction;
import com.agrimarket.payment.entity.RefundRecord;
import com.agrimarket.payment.repository.PaymentTransactionRepository;
import com.agrimarket.payment.repository.RefundRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentTransactionRepository paymentRepository;
    private final RefundRecordRepository refundRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${payment.gateway.provider:RAZORPAY_SANDBOX}")
    private String defaultGatewayProvider;

    @Value("${payment.razorpay.key-secret:rzp_secret_sandbox_demo}")
    private String razorpayKeySecret;

    @Value("${payment.razorpay.webhook-secret:whsec_agri_sandbox_2026}")
    private String webhookSecret;

    @Value("${payment.sandbox.allow-auto-verify:true}")
    private boolean allowSandboxAutoVerify = true;

    @Transactional
    public PaymentTransaction initiatePayment(AuthenticatedUser buyer, InitiatePaymentRequest req) {
        String idempKey = (req.getIdempotencyKey() != null && !req.getIdempotencyKey().isBlank())
                ? req.getIdempotencyKey()
                : "PAY-" + req.getOrderId() + "-" + buyer.getUserId();

        var existing = paymentRepository.findByIdempotencyKey(idempKey);
        if (existing.isPresent()) {
            return existing.get(); // idempotent duplicate prevention
        }

        String provider = (req.getGatewayProvider() != null && !req.getGatewayProvider().isBlank())
                ? req.getGatewayProvider()
                : defaultGatewayProvider;

        String prefix = provider.startsWith("CASHFREE") ? "cf_order_test_" : "order_rzp_test_";
        String gatewayOrderId = prefix + UUID.randomUUID().toString().replace("-", "").substring(0, 14);

        // Sanitize masked hint so raw card numbers or CVV are NEVER persisted
        String safeHint = sanitizeInstrumentHint(req.getPaymentMethod(), req.getMaskedInstrumentHint());

        PaymentTransaction tx = PaymentTransaction.builder()
                .idempotencyKey(idempKey)
                .orderId(req.getOrderId())
                .orderNumber(req.getOrderNumber())
                .buyerId(buyer.getUserId())
                .farmerId(req.getFarmerId())
                .gatewayProvider(provider)
                .gatewayOrderId(gatewayOrderId)
                .paymentMethod(req.getPaymentMethod())
                .maskedInstrumentHint(safeHint)
                .totalAmount(req.getTotalAmount())
                .farmerProceeds(req.getFarmerProceeds())
                .transportAmount(req.getTransportAmount())
                .commissionAmount(req.getCommissionAmount())
                .status("INITIATED")
                .reconciliationStatus("PENDING")
                .build();

        tx = paymentRepository.save(tx);
        publishPaymentEvent(KafkaTopics.PAYMENT_INITIATED, tx);
        return tx;
    }

    @Transactional
    public PaymentTransaction verifyPayment(VerifyPaymentRequest req) {
        return verifyPaymentInternal(null, req, false);
    }

    @Transactional
    public PaymentTransaction verifyPayment(AuthenticatedUser caller, VerifyPaymentRequest req) {
        return verifyPaymentInternal(caller, req, false);
    }

    private PaymentTransaction verifyPaymentInternal(AuthenticatedUser caller, VerifyPaymentRequest req, boolean webhookVerified) {
        PaymentTransaction tx = paymentRepository.findByGatewayOrderId(req.getGatewayOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Payment order not found: " + req.getGatewayOrderId()));

        if (!webhookVerified && caller != null
                && !caller.getUserId().equals(tx.getBuyerId())
                && !"ADMIN".equals(caller.getRole())) {
            throw new BusinessException("Not authorized to verify this payment", HttpStatus.FORBIDDEN, "FORBIDDEN");
        }

        if ("SUCCESS".equals(tx.getStatus())) {
            return tx; // idempotent
        }

        if (!req.isSimulateSuccess()) {
            tx.setStatus("FAILED");
            tx.setFailureReason(req.getFailureReason() != null ? req.getFailureReason() : "Gateway payment declined");
            tx.setReconciliationStatus("FAILED");
            tx = paymentRepository.save(tx);
            publishPaymentEvent(KafkaTopics.PAYMENT_FAILED, tx);
            return tx;
        }

        // Verify HMAC signature unless already verified by webhook HMAC check or explicitly allowed in sandbox mode
        boolean sandboxAutoVerified = allowSandboxAutoVerify
                && "SANDBOX_AUTO_VERIFIED".equals(req.getGatewaySignature());
        if (!webhookVerified && !sandboxAutoVerified) {
            if (req.getGatewaySignature() == null || req.getGatewaySignature().isBlank()) {
                throw new BusinessException("Missing payment gateway signature", HttpStatus.BAD_REQUEST, "INVALID_SIGNATURE");
            }
            String expected = computeHmacSha256(req.getGatewayOrderId() + "|" + req.getGatewayPaymentId(), razorpayKeySecret);
            if (!MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                    req.getGatewaySignature().getBytes(StandardCharsets.UTF_8))) {
                throw new BusinessException("Invalid payment gateway signature", HttpStatus.BAD_REQUEST, "INVALID_SIGNATURE");
            }
        }

        tx.setGatewayPaymentId(req.getGatewayPaymentId());
        tx.setStatus("SUCCESS");
        tx.setReconciliationStatus("RECONCILED");
        tx = paymentRepository.save(tx);
        publishPaymentEvent(KafkaTopics.PAYMENT_SUCCESSFUL, tx);
        return tx;
    }

    @Transactional
    public PaymentTransaction processWebhook(String rawPayload, String signatureHeader, Map<String, Object> payload) {
        if (signatureHeader == null || signatureHeader.isBlank()) {
            throw new BusinessException("Missing webhook signature header", HttpStatus.UNAUTHORIZED, "MISSING_SIGNATURE");
        }
        String expected = computeHmacSha256(rawPayload, webhookSecret);
        if (!MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                signatureHeader.getBytes(StandardCharsets.UTF_8))) {
            throw new BusinessException("Webhook HMAC verification failed", HttpStatus.UNAUTHORIZED, "INVALID_WEBHOOK_SIGNATURE");
        }

        String gatewayOrderId = String.valueOf(payload.get("gatewayOrderId"));
        String eventType = String.valueOf(payload.getOrDefault("event", "payment.captured"));
        String gatewayPaymentId = String.valueOf(payload.getOrDefault("gatewayPaymentId", "pay_wh_" + UUID.randomUUID().toString().substring(0, 8)));

        return verifyPaymentInternal(null, VerifyPaymentRequest.builder()
                .gatewayOrderId(gatewayOrderId)
                .gatewayPaymentId(gatewayPaymentId)
                .simulateSuccess(!"payment.failed".equalsIgnoreCase(eventType))
                .failureReason("payment.failed".equalsIgnoreCase(eventType) ? "Webhook reported failure" : null)
                .build(), true);
    }

    @Transactional
    public RefundRecord issueRefund(RefundRequest req) {
        PaymentTransaction tx = paymentRepository.findById(req.getPaymentId())
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + req.getPaymentId()));
        if (!"SUCCESS".equals(tx.getStatus())) {
            throw new BusinessException("Only successful payments can be refunded");
        }
        if (req.getRefundAmount().compareTo(tx.getTotalAmount()) > 0) {
            throw new BusinessException("Refund amount cannot exceed total payment");
        }
        tx.setStatus("REFUNDED");
        tx.setReconciliationStatus("REFUNDED");
        paymentRepository.save(tx);

        return refundRepository.save(RefundRecord.builder()
                .paymentId(tx.getId())
                .orderId(tx.getOrderId())
                .refundAmount(req.getRefundAmount())
                .gatewayRefundId("rfnd_test_" + UUID.randomUUID().toString().substring(0, 10))
                .reason(req.getReason())
                .status("PROCESSED")
                .build());
    }

    public List<PaymentTransaction> getBuyerPayments(Long buyerId) {
        return paymentRepository.findByBuyerIdOrderByCreatedAtDesc(buyerId);
    }

    public List<PaymentTransaction> getFarmerSettlements(Long farmerId) {
        return paymentRepository.findByFarmerIdOrderByCreatedAtDesc(farmerId);
    }

    public List<PaymentTransaction> getAllPayments() {
        return paymentRepository.findAll();
    }

    public String computeHmacSha256(String data, String secret) {
        try {
            Mac sha256Hmac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            sha256Hmac.init(secretKey);
            byte[] hash = sha256Hmac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to compute HMAC-SHA256", ex);
        }
    }

    private String sanitizeInstrumentHint(String method, String hint) {
        if (hint == null || hint.isBlank()) return method + " Sandbox";
        // Strip digits > 4 to guarantee raw card numbers are never stored
        String digitsOnly = hint.replaceAll("\\D", "");
        if (digitsOnly.length() >= 12) {
            return method + " ****" + digitsOnly.substring(digitsOnly.length() - 4);
        }
        return hint.length() > 30 ? hint.substring(0, 30) : hint;
    }

    private void publishPaymentEvent(String topic, PaymentTransaction tx) {
        try {
            kafkaTemplate.send(topic, String.valueOf(tx.getOrderId()), PaymentEvent.builder()
                    .paymentId(tx.getId())
                    .orderId(tx.getOrderId())
                    .orderNumber(tx.getOrderNumber())
                    .buyerId(tx.getBuyerId())
                    .farmerId(tx.getFarmerId())
                    .gatewayOrderId(tx.getGatewayOrderId())
                    .gatewayPaymentId(tx.getGatewayPaymentId())
                    .paymentMethod(tx.getPaymentMethod())
                    .totalAmount(tx.getTotalAmount())
                    .farmerProceeds(tx.getFarmerProceeds())
                    .transportAmount(tx.getTransportAmount())
                    .commissionAmount(tx.getCommissionAmount())
                    .status(tx.getStatus())
                    .failureReason(tx.getFailureReason())
                    .build());
        } catch (Exception ex) {
            log.warn("Failed to publish {} for order {}: {}", topic, tx.getOrderId(), ex.getMessage());
        }
    }
}
