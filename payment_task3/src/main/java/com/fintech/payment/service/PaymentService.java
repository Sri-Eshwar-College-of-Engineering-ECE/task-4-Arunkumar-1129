package com.fintech.payment.service;

import com.fintech.payment.dto.PaymentRequest;
import com.fintech.payment.dto.PaymentResponse;
import com.fintech.payment.dto.RefundRequest;
import com.fintech.payment.model.AuditLog;
import com.fintech.payment.model.Payment;
import com.fintech.payment.model.Payment.PaymentStatus;
import com.fintech.payment.repository.AuditLogRepository;
import com.fintech.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final AuditLogRepository auditLogRepository;

    @Transactional
    public PaymentResponse charge(PaymentRequest req, String userId) {
        // Idempotency check
        return paymentRepository.findByIdempotencyKey(req.getIdempotencyKey())
                .map(existing -> {
                    log.info("Idempotent request for key={}", req.getIdempotencyKey());
                    return PaymentResponse.from(existing);
                })
                .orElseGet(() -> {
                    Payment payment = new Payment();
                    payment.setIdempotencyKey(req.getIdempotencyKey());
                    payment.setUserId(userId);
                    payment.setAmount(req.getAmount());
                    payment.setCurrency(req.getCurrency());
                    payment.setDescription(req.getDescription());
                    payment.setStatus(PaymentStatus.COMPLETED);

                    Payment saved = paymentRepository.save(payment);
                    audit(saved.getId(), userId, "CHARGE", "Amount: " + req.getAmount() + " " + req.getCurrency());
                    log.info("Payment charged: id={}, user={}", saved.getId(), userId);
                    return PaymentResponse.from(saved);
                });
    }

    @Transactional
    public PaymentResponse refund(String paymentId, RefundRequest req, String userId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found"));

        if (!payment.getUserId().equals(userId)) {
            throw new SecurityException("Access denied");
        }
        if (payment.getStatus() != PaymentStatus.COMPLETED) {
            throw new IllegalStateException("Only COMPLETED payments can be refunded");
        }

        payment.setStatus(PaymentStatus.REFUNDED);
        payment.setRefundReason(req.getReason());
        Payment saved = paymentRepository.save(payment);
        audit(paymentId, userId, "REFUND", req.getReason());
        log.info("Payment refunded: id={}, user={}", paymentId, userId);
        return PaymentResponse.from(saved);
    }

    public PaymentResponse getStatus(String paymentId, String userId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found"));

        if (!payment.getUserId().equals(userId)) {
            throw new SecurityException("Access denied");
        }
        return PaymentResponse.from(payment);
    }

    public List<PaymentResponse> getHistory(String userId) {
        return paymentRepository.findByUserId(userId)
                .stream().map(PaymentResponse::from).toList();
    }

    private void audit(String paymentId, String userId, String action, String details) {
        auditLogRepository.save(AuditLog.of(paymentId, userId, action, details));
    }
}
