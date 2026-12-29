package com.agrimarket.notification.controller;

import com.agrimarket.common.dto.ApiResponse;
import com.agrimarket.common.security.AuthenticatedUser;
import com.agrimarket.notification.entity.NotificationRecord;
import com.agrimarket.notification.service.NotificationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "Multilingual template notifications, in-app alerts, and admin correction messages")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/my")
    public ApiResponse<List<NotificationRecord>> myNotifications(@AuthenticationPrincipal AuthenticatedUser user) {
        return ApiResponse.ok(notificationService.getUserNotifications(user.getUserId()));
    }

    @GetMapping("/my/unread-count")
    public ApiResponse<Map<String, Long>> unreadCount(@AuthenticationPrincipal AuthenticatedUser user) {
        return ApiResponse.ok(Map.of("unreadCount", notificationService.unreadCount(user.getUserId())));
    }

    @PatchMapping("/{id}/read")
    public ApiResponse<NotificationRecord> markRead(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ApiResponse.ok(notificationService.markAsRead(id, user.getUserId()));
    }

    @GetMapping("/admin/alerts")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<NotificationRecord>> adminAlerts() {
        return ApiResponse.ok(notificationService.getAdminAlerts());
    }

    @PostMapping("/admin/send-correction")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<NotificationRecord> sendCorrection(@RequestBody SendCorrectionRequest req) {
        return ApiResponse.ok("Correction notice dispatched", notificationService.sendCustomNotification(
                req.getRecipientUserId(),
                req.getRecipientRole() != null ? req.getRecipientRole() : "FARMER",
                "LISTING_CORRECTION",
                req.getLanguageCode() != null ? req.getLanguageCode() : "en",
                req.getTitle() != null ? req.getTitle() : "Listing Correction Requested",
                req.getParams(),
                req.getCustomMessage(),
                req.getChannel() != null ? req.getChannel() : "IN_APP"
        ));
    }

    @Data
    public static class SendCorrectionRequest {
        private Long recipientUserId;
        private String recipientRole;
        private String languageCode;
        private String title;
        private String customMessage;
        private Map<String, String> params;
        private String channel;
    }
}
