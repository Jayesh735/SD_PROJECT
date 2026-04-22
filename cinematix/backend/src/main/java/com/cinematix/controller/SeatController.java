package com.cinematix.controller;

import com.cinematix.dto.*;
import com.cinematix.service.SeatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/seats")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SeatController {

    private final SeatService seatService;

    /**
     * GET /api/seats/show/{showId}?sessionId=xxx
     * Returns all seats for a show with real-time availability.
     */
    @GetMapping("/show/{showId}")
    public ResponseEntity<ApiResponse<List<ShowSeatDto>>> getShowSeats(
            @PathVariable Long showId,
            @RequestParam(required = false) String sessionId) {
        return ResponseEntity.ok(ApiResponse.success(seatService.getShowSeats(showId, sessionId)));
    }

    /**
     * POST /api/seats/lock
     * Locks selected seats for the session. Core concurrency endpoint.
     */
    @PostMapping("/lock")
    public ResponseEntity<ApiResponse<SeatLockResponseDto>> lockSeats(
            @Valid @RequestBody SeatLockRequestDto request) {
        SeatLockResponseDto response = seatService.lockSeats(request);
        return ResponseEntity.ok(ApiResponse.success(response, response.getMessage()));
    }

    /**
     * DELETE /api/seats/lock/{sessionId}
     * Release locked seats (user goes back / cancels selection).
     */
    @DeleteMapping("/lock/{sessionId}")
    public ResponseEntity<ApiResponse<Void>> releaseSeats(@PathVariable String sessionId) {
        seatService.releaseSeats(sessionId);
        return ResponseEntity.ok(ApiResponse.success(null, "Seats released successfully"));
    }
}
