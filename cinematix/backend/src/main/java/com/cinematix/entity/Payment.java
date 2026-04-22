package com.cinematix.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Payment Entity - stores payment transaction details.
 *
 * SOLID - OCP: Payment processing is open for extension via Strategy Pattern
 * (see PaymentStrategy interface). This entity just stores the result.
 */
@Entity
@Table(name = "payments")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    private String transactionId;     // Gateway transaction ID
    private Double amount;
    private String currency;

    @Enumerated(EnumType.STRING)
    private PaymentMethod method;

    @Enumerated(EnumType.STRING)
    private PaymentStatus status;

    private LocalDateTime initiatedAt;
    private LocalDateTime completedAt;
    private String gatewayResponse;   // Raw response from payment gateway
    private String failureReason;

    public enum PaymentMethod {
        CREDIT_CARD, DEBIT_CARD, UPI, NET_BANKING, WALLET, PAYTM, GOOGLE_PAY
    }

    public enum PaymentStatus {
        PENDING, SUCCESS, FAILED, REFUNDED, TIMEOUT
    }
}
