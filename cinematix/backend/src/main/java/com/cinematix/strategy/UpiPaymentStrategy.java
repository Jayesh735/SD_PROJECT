package com.cinematix.strategy;

import com.cinematix.dto.PaymentRequestDto;
import com.cinematix.dto.PaymentResponseDto;
import com.cinematix.entity.Payment;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.util.UUID;

/**
 * UPI Payment Strategy
 * Simulates UPI gateway (GPay, PhonePe, Paytm UPI etc.)
 */
@Slf4j
@Component
public class UpiPaymentStrategy implements PaymentStrategy {

    @Override
    public PaymentResponseDto processPayment(PaymentRequestDto request) {
        log.info("Processing UPI payment of ₹{} for VPA: {}", request.getAmount(), request.getUpiId());

        // Simulate UPI gateway call (90% success rate)
        boolean success = Math.random() > 0.1;
        String txnId = "UPI" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();

        if (success) {
            log.info("UPI payment successful. TxnId: {}", txnId);
            return PaymentResponseDto.builder()
                    .success(true)
                    .transactionId(txnId)
                    .status(Payment.PaymentStatus.SUCCESS)
                    .message("Payment successful via UPI")
                    .gatewayResponse("{\"status\":\"SUCCESS\",\"upiTxnId\":\"" + txnId + "\"}")
                    .build();
        } else {
            log.warn("UPI payment failed. Possible: payment declined by bank.");
            return PaymentResponseDto.builder()
                    .success(false)
                    .transactionId(txnId)
                    .status(Payment.PaymentStatus.FAILED)
                    .message("UPI payment failed. Please try again.")
                    .failureReason("Transaction declined by bank")
                    .build();
        }
    }

    @Override
    public String getPaymentMethod() {
        return "UPI";
    }

    @Override
    public boolean validatePaymentDetails(PaymentRequestDto request) {
        // Validate UPI ID format: something@bank
        return request.getUpiId() != null && request.getUpiId().contains("@");
    }
}
