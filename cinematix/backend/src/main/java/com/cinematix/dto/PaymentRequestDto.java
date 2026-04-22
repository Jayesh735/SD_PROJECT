package com.cinematix.dto;

import com.cinematix.entity.Payment;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class PaymentRequestDto {

    @NotNull
    private Long bookingId;
    private String sessionId;

    @NotNull
    private Payment.PaymentMethod paymentMethod;

    private Double amount;

    // UPI fields
    private String upiId;

    // Card fields
    private String cardNumber;
    private String cvv;
    private String expiryMonth;
    private String expiryYear;
    private String cardHolderName;

    // Net Banking
    private String bankCode;
}
