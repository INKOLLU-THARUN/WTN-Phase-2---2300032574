package com.agrimarket.notification.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "notifications", indexes = {
        @Index(name = "idx_notif_user", columnList = "recipientUserId"),
        @Index(name = "idx_notif_event", columnList = "sourceEventId", unique = true)
})
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class NotificationRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, length = 80)
    private String sourceEventId;

    @Column(nullable = false)
    private Long recipientUserId;

    @Column(nullable = false, length = 20)
    private String recipientRole; // FARMER, BUYER, ADMIN

    @Column(nullable = false, length = 50)
    private String templateKey;

    @Column(nullable = false, length = 10)
    private String languageCode;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(nullable = false, length = 1000)
    private String message;

    @Column(nullable = false, length = 30)
    private String channel; // IN_APP, EMAIL, SMS

    @Column(nullable = false, length = 30)
    private String severity; // INFO, SUCCESS, WARNING, ALERT

    @Builder.Default
    private boolean readFlag = false;

    @CreationTimestamp
    private Instant createdAt;
}
