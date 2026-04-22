package com.cinematix.controller;

import com.cinematix.dto.*;
import com.cinematix.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class BookingController {

    private final BookingService bookingService;

    /**
     * POST /api/bookings/initiate
     * Creates a PENDING booking after seats are locked.
     */
    @PostMapping("/initiate")
    public ResponseEntity<ApiResponse<BookingDto>> initiateBooking(@RequestBody Map<String, Object> body) {
        Long showId = Long.valueOf(body.get("showId").toString());
        List<Long> seatIds = ((List<?>) body.get("showSeatIds"))
                .stream().map(o -> Long.valueOf(o.toString())).toList();
        String sessionId = body.get("sessionId").toString();
        Long userId = Long.valueOf(body.get("userId").toString());

        BookingDto booking = bookingService.initiateBooking(showId, seatIds, sessionId, userId);
        return ResponseEntity.ok(ApiResponse.success(booking, "Booking initiated. Complete payment to confirm."));
    }

    /**
     * POST /api/bookings/payment
     * Processes payment and confirms the booking.
     */
    @PostMapping("/payment")
    public ResponseEntity<ApiResponse<PaymentResponseDto>> processPayment(
            @Valid @RequestBody PaymentRequestDto request) {
        PaymentResponseDto response = bookingService.processPayment(request);
        String message = response.isSuccess() ? "Payment successful! Your booking is confirmed." : "Payment failed. Please try again.";
        return ResponseEntity.ok(ApiResponse.success(response, message));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BookingDto>> getBooking(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(bookingService.getBooking(id)));
    }

    @GetMapping("/ref/{reference}")
    public ResponseEntity<ApiResponse<BookingDto>> getByReference(@PathVariable String reference) {
        return ResponseEntity.ok(ApiResponse.success(bookingService.getBookingByReference(reference)));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<BookingDto>>> getUserBookings(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.success(bookingService.getUserBookings(userId)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> cancelBooking(
            @PathVariable Long id, @RequestParam String sessionId) {
        bookingService.cancelBooking(id, sessionId);
        return ResponseEntity.ok(ApiResponse.success(null, "Booking cancelled successfully"));
    }
}
