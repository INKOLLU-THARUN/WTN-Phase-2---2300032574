package com.agrimarket.payment.service;

import com.agrimarket.common.exception.BusinessException;
import com.agrimarket.common.security.AuthenticatedUser;
import com.agrimarket.payment.dto.PaymentDtos.InitiatePaymentRequest;
import com.agrimarket.payment.dto.PaymentDtos.VerifyPaymentRequest;
import com.agrimarket.payment.entity.PaymentTransaction;
import com.agrimarket.payment.repository.PaymentTransactionRepository;
import com.agrimarket.payment.repository.RefundRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock private PaymentTransactionRepository paymentRepository;
    @Mock private RefundRecordRepository refundRepository;
    @Mock private KafkaTemplate<String, Object> kafkaTemplate;

    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        paymentService = new PaymentService(paymentRepository, refundRepository, kafkaTemplate);
        ReflectionTestUtils.setField(paymentService, "defaultGatewayProvider", "RAZORPAY_SANDBOX");
        ReflectionTestUtils.setField(paymentService, "razorpayKeySecret", "rzp_secret_sandbox_demo");
        ReflectionTestUtils.setField(paymentService, "webhookSecret", "whsec_agri_sandbox_2026");
    }

    @Test
    void initiatePayment_shouldNeverStoreRawCardDigits() {
        AuthenticatedUser buyer = new AuthenticatedUser(4L, "vikram@agrimarket.in", "WHOLESALER", "Vikram");
        when(paymentRepository.findByIdempotencyKey("KEY-1")).thenReturn(Optional.empty());
        when(paymentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        InitiatePaymentRequest req = InitiatePaymentRequest.builder()
                .orderId(10L).orderNumber("ORD-10").farmerId(2L)
                .paymentMethod("CREDIT_CARD")
                .maskedInstrumentHint("4111111111114242")
                .totalAmount(BigDecimal.valueOf(20000))
                .farmerProceeds(BigDecimal.valueOf(17500))
                .transportAmount(BigDecimal.valueOf(2000))
                .commissionAmount(BigDecimal.valueOf(500))
                .idempotencyKey("KEY-1")
                .build();

        PaymentTransaction tx = paymentService.initiatePayment(buyer, req);
        assertEquals("CREDIT_CARD ****4242", tx.getMaskedInstrumentHint());
        assertFalse(tx.getMaskedInstrumentHint().contains("411111"));
    }

    @Test
    void verifyPayment_shouldRejectInvalidSignature() {
        PaymentTransaction tx = PaymentTransaction.builder()
                .id(1L).orderId(10L).gatewayOrderId("order_rzp_1").status("INITIATED").build();
        when(paymentRepository.findByGatewayOrderId("order_rzp_1")).thenReturn(Optional.of(tx));

        VerifyPaymentRequest req = VerifyPaymentRequest.builder()
                .gatewayOrderId("order_rzp_1")
                .gatewayPaymentId("pay_123")
                .gatewaySignature("bad_sig")
                .simulateSuccess(true)
                .build();

        BusinessException ex = assertThrows(BusinessException.class, () -> paymentService.verifyPayment(req));
        assertEquals("INVALID_SIGNATURE", ex.getErrorCode());
    }

    @Test
    void verifyPayment_shouldRejectSandboxAutoVerifyWhenDisabled() {
        ReflectionTestUtils.setField(paymentService, "allowSandboxAutoVerify", false);
        PaymentTransaction tx = PaymentTransaction.builder()
                .id(2L).orderId(11L).gatewayOrderId("order_rzp_2").status("INITIATED").build();
        when(paymentRepository.findByGatewayOrderId("order_rzp_2")).thenReturn(Optional.of(tx));

        VerifyPaymentRequest req = VerifyPaymentRequest.builder()
                .gatewayOrderId("order_rzp_2")
                .gatewayPaymentId("pay_456")
                .gatewaySignature("SANDBOX_AUTO_VERIFIED")
                .simulateSuccess(true)
                .build();

        BusinessException ex = assertThrows(BusinessException.class, () -> paymentService.verifyPayment(req));
        assertEquals("INVALID_SIGNATURE", ex.getErrorCode());
    }

    @Test
    void verifyPayment_shouldRejectMissingSignatureWhenAutoVerifyDisabled() {
        ReflectionTestUtils.setField(paymentService, "allowSandboxAutoVerify", false);
        PaymentTransaction tx = PaymentTransaction.builder()
                .id(3L).orderId(12L).gatewayOrderId("order_rzp_3").status("INITIATED").build();
        when(paymentRepository.findByGatewayOrderId("order_rzp_3")).thenReturn(Optional.of(tx));

        VerifyPaymentRequest req = VerifyPaymentRequest.builder()
                .gatewayOrderId("order_rzp_3")
                .gatewayPaymentId("pay_789")
                .gatewaySignature(null)
                .simulateSuccess(true)
                .build();

        BusinessException ex = assertThrows(BusinessException.class, () -> paymentService.verifyPayment(req));
        assertEquals("INVALID_SIGNATURE", ex.getErrorCode());
    }

    @Test
    void processWebhook_shouldSucceedEvenWhenSandboxAutoVerifyDisabled() {
        ReflectionTestUtils.setField(paymentService, "allowSandboxAutoVerify", false);
        PaymentTransaction tx = PaymentTransaction.builder()
                .id(4L).orderId(13L).gatewayOrderId("order_rzp_4").status("INITIATED").build();
        when(paymentRepository.findByGatewayOrderId("order_rzp_4")).thenReturn(Optional.of(tx));
        when(paymentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        String rawPayload = "{\"gatewayOrderId\":\"order_rzp_4\",\"event\":\"payment.captured\",\"gatewayPaymentId\":\"pay_wh_1\"}";
        String sig = paymentService.computeHmacSha256(rawPayload, "whsec_agri_sandbox_2026");

        PaymentTransaction result = paymentService.processWebhook(
                rawPayload,
                sig,
                java.util.Map.of("gatewayOrderId", "order_rzp_4", "event", "payment.captured", "gatewayPaymentId", "pay_wh_1")
        );

        assertEquals("SUCCESS", result.getStatus());
        assertEquals("pay_wh_1", result.getGatewayPaymentId());
    }

    @Test
    void verifyPayment_shouldRejectUnauthorizedCallerAndAllowOwnerOrAdmin() {
        PaymentTransaction tx = PaymentTransaction.builder()
                .id(5L).orderId(14L).buyerId(4L).gatewayOrderId("order_rzp_5").status("INITIATED").build();
        when(paymentRepository.findByGatewayOrderId("order_rzp_5")).thenReturn(Optional.of(tx));
        when(paymentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        VerifyPaymentRequest req = VerifyPaymentRequest.builder()
                .gatewayOrderId("order_rzp_5").gatewayPaymentId("pay_1")
                .gatewaySignature("SANDBOX_AUTO_VERIFIED").simulateSuccess(true).build();

        AuthenticatedUser intruder = new AuthenticatedUser(99L, "bad@x.com", "CUSTOMER", "Bad");
        BusinessException ex = assertThrows(BusinessException.class, () -> paymentService.verifyPayment(intruder, req));
        assertEquals("FORBIDDEN", ex.getErrorCode());

        AuthenticatedUser owner = new AuthenticatedUser(4L, "buyer@x.com", "WHOLESALER", "Owner");
        assertEquals("SUCCESS", paymentService.verifyPayment(owner, req).getStatus());
    }
}
