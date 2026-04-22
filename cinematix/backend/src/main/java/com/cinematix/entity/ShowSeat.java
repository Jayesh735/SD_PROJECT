package com.cinematix.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * ShowSeat Entity - represents the state of a specific seat for a specific show.
 *
 * SYSTEM DESIGN NOTE:
 * This is the key entity for concurrency handling.
 * - Uses @Version for Optimistic Locking to prevent double-booking
 * - lockedBy + lockExpiresAt implements temporary seat reservation (like BookMyShow's 10-min timer)
 * - Status transitions: AVAILABLE -> LOCKED -> BOOKED (or LOCKED -> AVAILABLE on timeout)
 *
 * SOLID: SRP - only manages seat availability state per show.
 */
@Entity
@Table(name = "show_seats",
    indexes = {
        @Index(name = "idx_show_seat", columnList = "show_id, seat_id", unique = true),
        @Index(name = "idx_show_seat_status", columnList = "show_id, status")
    }
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ShowSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "show_id", nullable = false)
    private Show show;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seat_id", nullable = false)
    private Seat seat;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SeatStatus status;

    private Double price;

    // === Seat Locking Fields ===
    private String lockedBySessionId; // who locked this seat
    private LocalDateTime lockExpiresAt; // auto-unlock after this time

    // === Optimistic Locking ===
    // Prevents two transactions from simultaneously booking the same seat
    @Version
    private Long version;

    // === Booking reference after payment ===
    private Long bookingId;

    public enum SeatStatus {
        AVAILABLE,
        LOCKED,    // Temporarily held during payment (10-min window)
        BOOKED,    // Successfully paid and confirmed
        BLOCKED    // Admin blocked
    }

    public boolean isLockExpired() {
        return lockExpiresAt != null && LocalDateTime.now().isAfter(lockExpiresAt);
    }

    public boolean isLockedBySession(String sessionId) {
        return sessionId != null && sessionId.equals(this.lockedBySessionId)
               && !isLockExpired();
    }
}
