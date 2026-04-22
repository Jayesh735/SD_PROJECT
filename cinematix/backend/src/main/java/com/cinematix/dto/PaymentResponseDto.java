package com.cinematix.dto;

import com.cinematix.entity.Payment;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class PaymentResponseDto {
    private boolean success;
    private String transactionId;
    private Payment.PaymentStatus status;
    private String message;
    private String gatewayResponse;
    private String failureReason;
    private String bookingReference;
    private Double amountPaid;
}
