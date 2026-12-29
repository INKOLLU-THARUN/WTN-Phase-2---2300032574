package com.agrimarket.notification.repository;

import com.agrimarket.notification.entity.NotificationRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<NotificationRecord, Long> {
    boolean existsBySourceEventId(String sourceEventId);
    List<NotificationRecord> findByRecipientUserIdOrderByCreatedAtDesc(Long recipientUserId);
    List<NotificationRecord> findByRecipientRoleOrderByCreatedAtDesc(String recipientRole);
    long countByRecipientUserIdAndReadFlagFalse(Long recipientUserId);
}
