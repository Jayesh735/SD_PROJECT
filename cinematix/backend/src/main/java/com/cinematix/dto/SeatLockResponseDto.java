package com.cinematix.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class SeatLockResponseDto {
    private boolean success;
    private String message;
    private List<Long> lockedSeatIds;
    private LocalDateTime lockExpiresAt;
    private Long bookingId;
    private Double totalAmount;
    private Double convenienceFee;
    private Double finalAmount;
    private String sessionId;
}
