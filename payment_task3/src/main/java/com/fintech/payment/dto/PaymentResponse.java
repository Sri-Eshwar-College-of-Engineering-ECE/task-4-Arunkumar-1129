package com.fintech.payment.dto;

import com.fintech.payment.model.Payment;
import lombok.Data;
import java.math.BigDecimal;
import java.time.Instant;

@Data
public class PaymentResponse {
    private String id;
    private String idempotencyKey;
    private BigDecimal amount;
    private String currency;
    private String description;
    private String status;
    private Instant createdAt;
    private Instant updatedAt;

    public static PaymentResponse from(Payment payment) {
        PaymentResponse res = new PaymentResponse();
        res.id = payment.getId();
        res.idempotencyKey = payment.getIdempotencyKey();
        res.amount = payment.getAmount();
        res.currency = payment.getCurrency();
        res.description = payment.getDescription();
        res.status = payment.getStatus().name();
        res.createdAt = payment.getCreatedAt();
        res.updatedAt = payment.getUpdatedAt();
        return res;
    }
}
