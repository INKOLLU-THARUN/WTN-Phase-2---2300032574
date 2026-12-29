package com.agrimarket.notification.service;

import com.agrimarket.common.events.KafkaTopics;
import com.agrimarket.common.events.MarketplaceEvents.*;
import com.agrimarket.common.exception.ResourceNotFoundException;
import com.agrimarket.notification.entity.NotificationRecord;
import com.agrimarket.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationTemplateRegistry templateRegistry;
    private final UserLanguageLookupClient languageLookupClient;

    @KafkaListener(topics = KafkaTopics.PAYMENT_SUCCESSFUL, groupId = "notification-service-group")
    @Transactional
    public void onPaymentSuccess(PaymentEvent event) {
        String eventKey = "PAY-OK-" + event.getEventId();
        if (notificationRepository.existsBySourceEventId(eventKey)) return;

        Map<String, String> params = Map.of(
                "order", String.valueOf(event.getOrderNumber() != null ? event.getOrderNumber() : event.getOrderId()),
                "amount", String.valueOf(event.getTotalAmount())
        );

        String buyerLang = languageLookupClient.resolvePreferredLanguage(event.getBuyerId());
        String farmerLang = languageLookupClient.resolvePreferredLanguage(event.getFarmerId());

        saveAndDispatch(eventKey + "-B", event.getBuyerId(), "BUYER", "ORDER_CONFIRMED", buyerLang,
                "Order Confirmed", templateRegistry.render("ORDER_CONFIRMED", buyerLang, params), "IN_APP", "SUCCESS");
        saveAndDispatch(eventKey + "-F", event.getFarmerId(), "FARMER", "ORDER_CONFIRMED", farmerLang,
                "New Paid Order Received", templateRegistry.render("ORDER_CONFIRMED", farmerLang, params), "IN_APP", "SUCCESS");
    }

    @KafkaListener(topics = KafkaTopics.PAYMENT_FAILED, groupId = "notification-service-group")
    @Transactional
    public void onPaymentFailure(PaymentEvent event) {
        String eventKey = "PAY-FAIL-" + event.getEventId();
        if (notificationRepository.existsBySourceEventId(eventKey)) return;

        String buyerLang = languageLookupClient.resolvePreferredLanguage(event.getBuyerId());
        String msg = templateRegistry.render("PAYMENT_FAILED", buyerLang, Map.of(
                "order", String.valueOf(event.getOrderId())
        ));
        saveAndDispatch(eventKey, event.getBuyerId(), "BUYER", "PAYMENT_FAILED", buyerLang,
                "Payment Failed", msg, "IN_APP", "WARNING");
    }

    @KafkaListener(topics = KafkaTopics.DELIVERY_STATUS_UPDATED, groupId = "notification-service-group")
    @Transactional
    public void onDeliveryUpdated(LogisticsEvent event) {
        String eventKey = "DELIV-" + event.getEventId();
        if (notificationRepository.existsBySourceEventId(eventKey)) return;

        String adminLang = languageLookupClient.resolvePreferredLanguage(1L);
        String msg = templateRegistry.render("SHIPMENT_UPDATE", adminLang, Map.of(
                "tracking", event.getTrackingNumber(),
                "status", event.getStatus(),
                "location", event.getCurrentLocation() != null ? event.getCurrentLocation() : "Transit Hub"
        ));
        saveAndDispatch(eventKey, 1L, "ADMIN", "SHIPMENT_UPDATE", adminLang,
                "Shipment Status Update", msg, "IN_APP", "INFO");
    }

    @KafkaListener(topics = KafkaTopics.LISTING_ERROR_DETECTED, groupId = "notification-service-group")
    @Transactional
    public void onListingErrorDetected(ListingErrorEvent event) {
        String eventKey = "AI-ERR-" + event.getEventId();
        if (notificationRepository.existsBySourceEventId(eventKey)) return;

        String adminLang = languageLookupClient.resolvePreferredLanguage(1L);
        saveAndDispatch(eventKey, 1L, "ADMIN", "ADMIN_LISTING_ALERT", adminLang,
                "AI Listing Review Alert: " + event.getProductName(),
                "Issues detected for product #" + event.getProductId() + ": " + event.getDetectedIssues(),
                "IN_APP", "ALERT");
    }

    @Transactional
    public NotificationRecord sendCustomNotification(Long recipientUserId, String role, String templateKey,
                                                     String languageCode, String title, Map<String, String> params,
                                                     String rawMessage, String channel) {
        String rendered = (rawMessage != null && !rawMessage.isBlank())
                ? rawMessage
                : templateRegistry.render(templateKey, languageCode, params);
        return saveAndDispatch(null, recipientUserId, role, templateKey, languageCode, title, rendered, channel, "WARNING");
    }

    public List<NotificationRecord> getUserNotifications(Long userId) {
        return notificationRepository.findByRecipientUserIdOrderByCreatedAtDesc(userId);
    }

    public List<NotificationRecord> getAdminAlerts() {
        return notificationRepository.findByRecipientRoleOrderByCreatedAtDesc("ADMIN");
    }

    public long unreadCount(Long userId) {
        return notificationRepository.countByRecipientUserIdAndReadFlagFalse(userId);
    }

    @Transactional
    public NotificationRecord markAsRead(Long id, Long userId) {
        NotificationRecord rec = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        if (rec.getRecipientUserId().equals(userId) || userId == 1L) {
            rec.setReadFlag(true);
            return notificationRepository.save(rec);
        }
        return rec;
    }

    private NotificationRecord saveAndDispatch(String sourceEventId, Long recipientUserId, String role,
                                               String templateKey, String languageCode, String title,
                                               String message, String channel, String severity) {
        NotificationRecord saved = notificationRepository.save(NotificationRecord.builder()
                .sourceEventId(sourceEventId)
                .recipientUserId(recipientUserId)
                .recipientRole(role)
                .templateKey(templateKey)
                .languageCode(languageCode != null ? languageCode : "en")
                .title(title)
                .message(message)
                .channel(channel != null ? channel : "IN_APP")
                .severity(severity)
                .build());
        log.info("[Dispatch {} -> user={} lang={}] {}: {}", saved.getChannel(), recipientUserId, saved.getLanguageCode(), title, message);
        return saved;
    }
}
