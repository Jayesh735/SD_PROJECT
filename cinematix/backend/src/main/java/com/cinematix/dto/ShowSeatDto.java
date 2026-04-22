package com.cinematix.dto;

import com.cinematix.entity.ShowSeat;
import lombok.*;
import java.time.LocalDateTime;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ShowSeatDto {
    private Long id;
    private Long seatId;
    private String seatCode;  // A1, B5 etc.
    private String rowLabel;
    private Integer seatNumber;
    private String category;  // RECLINER, PREMIUM, etc.
    private ShowSeat.SeatStatus status;
    private Double price;
    private boolean lockedByMe; // Is this seat locked by the current session?
    private LocalDateTime lockExpiresAt;
}
