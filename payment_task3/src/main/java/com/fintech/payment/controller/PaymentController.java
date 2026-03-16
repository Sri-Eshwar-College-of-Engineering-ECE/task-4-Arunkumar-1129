package com.fintech.payment.controller;

import com.fintech.payment.config.RateLimitConfig;
import com.fintech.payment.dto.*;
import com.fintech.payment.service.PaymentService;
import io.github.bucket4j.Bucket;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final RateLimitConfig rateLimitConfig;

    @PostMapping("/charge")
    public ResponseEntity<?> charge(@Valid @RequestBody PaymentRequest request,
                                    @AuthenticationPrincipal UserDetails userDetails) {
        if (!tryConsume(userDetails.getUsername())) return rateLimitExceeded();
        PaymentResponse response = paymentService.charge(request, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{paymentId}/refund")
    public ResponseEntity<?> refund(@PathVariable String paymentId,
                                    @Valid @RequestBody RefundRequest request,
                                    @AuthenticationPrincipal UserDetails userDetails) {
        if (!tryConsume(userDetails.getUsername())) return rateLimitExceeded();
        return ResponseEntity.ok(paymentService.refund(paymentId, request, userDetails.getUsername()));
    }

    @GetMapping("/{paymentId}/status")
    public ResponseEntity<?> status(@PathVariable String paymentId,
                                    @AuthenticationPrincipal UserDetails userDetails) {
        if (!tryConsume(userDetails.getUsername())) return rateLimitExceeded();
        return ResponseEntity.ok(paymentService.getStatus(paymentId, userDetails.getUsername()));
    }

    @GetMapping("/history")
    public ResponseEntity<List<PaymentResponse>> history(@AuthenticationPrincipal UserDetails userDetails) {
        if (!tryConsume(userDetails.getUsername())) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        return ResponseEntity.ok(paymentService.getHistory(userDetails.getUsername()));
    }

    private boolean tryConsume(String userId) {
        Bucket bucket = rateLimitConfig.resolveBucket(userId);
        return bucket.tryConsume(1);
    }

    private ResponseEntity<Map<String, String>> rateLimitExceeded() {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body(Map.of("error", "Rate limit exceeded. Try again later."));
    }
}
