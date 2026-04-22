package com.cinematix.service;

import com.cinematix.dto.SeatLockRequestDto;
import com.cinematix.dto.SeatLockResponseDto;
import com.cinematix.dto.ShowSeatDto;
import java.util.List;

/**
 * SeatService - Interface Segregation Principle (ISP).
 * Only seat-related operations. Not mixed with booking or payment.
 *
 * SYSTEM DESIGN - Seat Locking Flow:
 * 1. User selects seats → frontend calls lockSeats()
 * 2. Backend acquires DB-level pessimistic lock on those rows
 * 3. Sets status = LOCKED with lockExpiresAt = now + 10 minutes
 * 4. User goes to payment page (10 min timer starts)
 * 5. On payment success → BookingService confirms seats (BOOKED)
 * 6. On timeout / cancel → scheduler calls releaseExpiredLocks()
 */
public interface SeatService {

    /**
     * Get all seats for a show with their current availability status.
     */
    List<ShowSeatDto> getShowSeats(Long showId, String sessionId);

    /**
     * Lock selected seats for a session.
     * Uses pessimistic locking + optimistic locking for concurrency safety.
     * @throws com.cinematix.exception.SeatNotAvailableException if any seat is already locked/booked
     */
    SeatLockResponseDto lockSeats(SeatLockRequestDto request);

    /**
     * Release seats locked by a session (user goes back / cancels).
     */
    void releaseSeats(String sessionId);

    /**
     * Scheduled task: release all expired locks.
     * Called every 60 seconds by Spring @Scheduled.
     */
    void releaseExpiredLocks();
}
