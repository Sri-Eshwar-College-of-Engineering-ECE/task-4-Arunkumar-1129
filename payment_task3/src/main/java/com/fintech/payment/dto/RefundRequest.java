package com.fintech.payment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RefundRequest {

    @NotBlank(message = "Refund reason is required")
    @Size(max = 255)
    private String reason;
}
