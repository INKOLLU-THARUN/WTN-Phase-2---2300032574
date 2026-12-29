package com.agrimarket.auth.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "auth_audit_logs")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class AuthAuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String action;

    @Column(length = 150)
    private String email;

    @Column(length = 30)
    private String role;

    @Column(length = 255)
    private String details;

    @CreationTimestamp
    private Instant createdAt;
}
