package com.cinematix.strategy;

import com.cinematix.dto.PaymentRequestDto;
import com.cinematix.dto.PaymentResponseDto;

/**
 * PaymentStrategy - Strategy Pattern (Behavioral)
 *
 * SOLID - OCP (Open/Closed Principle):
 * The system is OPEN for extension (add PhonePe, Stripe, etc.)
 * but CLOSED for modification (existing code doesn't change).
 *
 * SOLID - LSP (Liskov Substitution):
 * Any PaymentStrategy implementation can substitute another
 * without breaking the PaymentService.
 *
 * SOLID - ISP (Interface Segregation):
 * This interface has only payment-related methods.
 * No unrelated methods forced on implementors.
 *
 * SYSTEM DESIGN: In a real system, each gateway would be a separate microservice.
 * Here we simulate the gateway responses.
 */
public interface PaymentStrategy {

    /**
     * Process a payment and return the result.
     * @param request contains amount, method, card/UPI details
     * @return PaymentResponse with transactionId and status
     */
    PaymentResponseDto processPayment(PaymentRequestDto request);

    /**
     * Get the payment method this strategy handles.
     */
    String getPaymentMethod();

    /**
     * Validate if the payment details are correct before processing.
     */
    boolean validatePaymentDetails(PaymentRequestDto request);
}
