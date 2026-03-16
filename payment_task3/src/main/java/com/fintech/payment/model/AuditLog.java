package com.fintech.payment.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.Instant;

@Data
@Entity
@Table(name = "audit_logs")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String paymentId;

    @Column(nullable = false)
    private String userId;

    @Column(nullable = false)
    private String action;

    private String details;

    @Column(nullable = false, updatable = false)
    private Instant timestamp = Instant.now();

    public static AuditLog of(String paymentId, String userId, String action, String details) {
        AuditLog log = new AuditLog();
        log.paymentId = paymentId;
        log.userId = userId;
        log.action = action;
        log.details = details;
        return log;
    }
}
