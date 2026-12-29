package com.agrimarket.notification.service;

import com.agrimarket.common.events.MarketplaceEvents.PaymentEvent;
import com.agrimarket.notification.entity.NotificationRecord;
import com.agrimarket.notification.repository.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock private NotificationRepository notificationRepository;
    @Mock private UserLanguageLookupClient languageLookupClient;

    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        notificationService = new NotificationService(notificationRepository, new NotificationTemplateRegistry(), languageLookupClient);
    }

    @Test
    void onPaymentSuccess_resolvesBuyerAndFarmerLanguagesIndependently() {
        when(notificationRepository.existsBySourceEventId(any())).thenReturn(false);
        when(languageLookupClient.resolvePreferredLanguage(4L)).thenReturn("hi");
        when(languageLookupClient.resolvePreferredLanguage(2L)).thenReturn("te");
        when(notificationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        PaymentEvent event = PaymentEvent.builder()
                .eventId("evt-1")
                .orderId(101L)
                .orderNumber("ORD-101")
                .buyerId(4L)
                .farmerId(2L)
                .totalAmount(BigDecimal.valueOf(5000))
                .build();

        notificationService.onPaymentSuccess(event);

        ArgumentCaptor<NotificationRecord> captor = ArgumentCaptor.forClass(NotificationRecord.class);
        verify(notificationRepository, times(2)).save(captor.capture());
        List<NotificationRecord> saved = captor.getAllValues();

        NotificationRecord buyerNotif = saved.get(0);
        NotificationRecord farmerNotif = saved.get(1);
        assertEquals("hi", buyerNotif.getLanguageCode());
        assertTrue(buyerNotif.getMessage().contains("ऑर्डर"));
        assertEquals("te", farmerNotif.getLanguageCode());
        assertTrue(farmerNotif.getMessage().contains("ఆర్డర్"));
    }

    @Test
    void onPaymentSuccess_isIdempotentWhenSourceEventAlreadyProcessed() {
        when(notificationRepository.existsBySourceEventId("PAY-OK-evt-dup")).thenReturn(true);

        notificationService.onPaymentSuccess(PaymentEvent.builder().eventId("evt-dup").orderId(1L).build());

        verify(notificationRepository, never()).save(any());
        verifyNoInteractions(languageLookupClient);
    }

    @Test
    void onPaymentFailure_fallsBackToEnglishWhenLookupReturnsEn() {
        when(notificationRepository.existsBySourceEventId(any())).thenReturn(false);
        when(languageLookupClient.resolvePreferredLanguage(6L)).thenReturn("en");
        when(notificationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        notificationService.onPaymentFailure(PaymentEvent.builder().eventId("evt-fail").orderId(55L).buyerId(6L).build());

        ArgumentCaptor<NotificationRecord> captor = ArgumentCaptor.forClass(NotificationRecord.class);
        verify(notificationRepository).save(captor.capture());
        assertEquals("en", captor.getValue().getLanguageCode());
        assertTrue(captor.getValue().getMessage().contains("Payment failed for Order #55"));
    }
}
