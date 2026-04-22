package com.cinematix.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.util.List;

/**
 * Request to lock seats for a show session.
 * sessionId ties the lock to the user's browser session.
 */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class SeatLockRequestDto {

    @NotNull(message = "Show ID is required")
    private Long showId;

    @NotEmpty(message = "At least one seat must be selected")
    private List<Long> showSeatIds;

    @NotNull(message = "Session ID is required")
    private String sessionId;

    private Long userId; // Optional if user is logged in
}
