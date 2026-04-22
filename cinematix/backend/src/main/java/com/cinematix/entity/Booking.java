package com.cinematix.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Booking Entity - the confirmed ticket purchase record.
 *
 * SYSTEM DESIGN NOTE:
 * A Booking is only created AFTER payment is successful.
 * Before that, seats are in LOCKED state temporarily.
 * This is the "eventual consistency" model for ticket booking.
 */
@Entity
@Table(name = "bookings")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String bookingReference; // e.g., CMX20241215ABC123

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "show_id", nullable = false)
    private Show show;

    @ElementCollection
    @CollectionTable(name = "booking_seats", joinColumns = @JoinColumn(name = "booking_id"))
    @Column(name = "show_seat_id")
    private List<Long> showSeatIds;

    private Double totalAmount;
    private Double convenienceFee;
    private Double finalAmount;

    @Enumerated(EnumType.STRING)
    private BookingStatus status;

    private LocalDateTime bookedAt;
    private String sessionId; // Links to seat locks

    @OneToOne(mappedBy = "booking", cascade = CascadeType.ALL)
    private Payment payment;

    public enum BookingStatus {
        PENDING,    // Seats locked, awaiting payment
        CONFIRMED,  // Payment done
        CANCELLED,  // User cancelled
        EXPIRED     // Payment timeout
    }
}
