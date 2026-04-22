package com.cinematix.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Seat Entity - individual seat in a Screen.
 * Seat categories determine pricing.
 */
@Entity
@Table(name = "seats")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String rowLabel;    // A, B, C...
    private Integer seatNumber; // 1, 2, 3...
    private String seatCode;    // A1, B5 etc.

    @Enumerated(EnumType.STRING)
    private SeatCategory category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "screen_id", nullable = false)
    private Screen screen;

    public enum SeatCategory {
        RECLINER, PREMIUM, EXECUTIVE, NORMAL
    }
}
