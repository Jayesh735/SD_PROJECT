package com.cinematix.service;

import com.cinematix.dto.BookingDto;
import com.cinematix.dto.PaymentRequestDto;
import com.cinematix.dto.PaymentResponseDto;
import java.util.List;

/**
 * BookingService - manages the full booking lifecycle.
 *
 * SYSTEM DESIGN - Booking State Machine:
 *
 *   SEAT SELECTION
 *       ↓
 *   lockSeats() → ShowSeat.status = LOCKED
 *       ↓
 *   initiateBooking() → Booking.status = PENDING
 *       ↓
 *   processPayment() → Payment processed via PaymentStrategy
 *       ↓ success            ↓ failure / timeout
 *   confirmBooking()    cancelBooking()
 *   CONFIRMED           EXPIRED / CANCELLED
 *   ShowSeat = BOOKED   ShowSeat = AVAILABLE
 */
public interface BookingService {
    BookingDto initiateBooking(Long showId, List<Long> showSeatIds, String sessionId, Long userId);
    PaymentResponseDto processPayment(PaymentRequestDto request);
    BookingDto getBooking(Long bookingId);
    BookingDto getBookingByReference(String reference);
    List<BookingDto> getUserBookings(Long userId);
    void cancelBooking(Long bookingId, String sessionId);
}
