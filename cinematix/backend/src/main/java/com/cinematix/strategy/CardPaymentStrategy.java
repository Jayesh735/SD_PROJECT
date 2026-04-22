package com.cinematix.strategy;

import com.cinematix.dto.PaymentRequestDto;
import com.cinematix.dto.PaymentResponseDto;
import com.cinematix.entity.Payment;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.util.UUID;

/**
 * Card Payment Strategy - handles both Credit and Debit cards.
 * In production: would integrate with Razorpay / Stripe / PayU.
 */
@Slf4j
@Component
public class CardPaymentStrategy implements PaymentStrategy {

    @Override
    public PaymentResponseDto processPayment(PaymentRequestDto request) {
        log.info("Processing card payment of ₹{}", request.getAmount());

        // Mask card number for logging
        String maskedCard = "****-****-****-" + request.getCardNumber().substring(request.getCardNumber().length() - 4);
        log.info("Processing card: {}", maskedCard);

        boolean success = Math.random() > 0.05; // 95% success rate for cards
        String txnId = "CARD" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();

        if (success) {
            return PaymentResponseDto.builder()
                    .success(true)
                    .transactionId(txnId)
                    .status(Payment.PaymentStatus.SUCCESS)
                    .message("Payment successful via Card")
                    .gatewayResponse("{\"status\":\"SUCCESS\",\"rrn\":\"" + txnId + "\",\"maskedCard\":\"" + maskedCard + "\"}")
                    .build();
        } else {
            return PaymentResponseDto.builder()
                    .success(false)
                    .transactionId(txnId)
                    .status(Payment.PaymentStatus.FAILED)
                    .message("Card payment failed.")
                    .failureReason("Insufficient funds or card declined")
                    .build();
        }
    }

    @Override
    public String getPaymentMethod() {
        return "CARD";
    }

    @Override
    public boolean validatePaymentDetails(PaymentRequestDto request) {
        return request.getCardNumber() != null
                && request.getCardNumber().replaceAll("\\s", "").length() == 16
                && request.getCvv() != null
                && request.getCvv().length() == 3
                && request.getExpiryMonth() != null
                && request.getExpiryYear() != null;
    }
}
