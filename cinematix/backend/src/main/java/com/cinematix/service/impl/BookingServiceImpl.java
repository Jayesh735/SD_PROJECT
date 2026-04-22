package com.cinematix.service.impl;

import com.cinematix.dto.*;
import com.cinematix.entity.*;
import com.cinematix.exception.*;
import com.cinematix.factory.PaymentStrategyFactory;
import com.cinematix.observer.BookingObserver;
import com.cinematix.repository.*;
import com.cinematix.service.BookingService;
import com.cinematix.strategy.PaymentStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final UserRepository userRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentStrategyFactory paymentStrategyFactory;
    private final List<BookingObserver> observers;

    private static final double CONVENIENCE_FEE_PERCENT = 0.03;
    private static final String BOOKING_REF_PREFIX = "CMX";

    @Override
    @Transactional
    public BookingDto initiateBooking(Long showId, List<Long> showSeatIds, String sessionId, Long userId) {
        Show show = showRepository.findById(showId)
                .orElseThrow(() -> new ResourceNotFoundException("Show not found: " + showId));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        List<ShowSeat> lockedSeats = showSeatRepository.findAllById(showSeatIds);
        for (ShowSeat seat : lockedSeats) {
            if (!seat.isLockedBySession(sessionId)) {
                throw new SeatNotAvailableException("Seat " + seat.getSeat().getSeatCode() +
                        " is not locked by your session. Please re-select.");
            }
        }

        double totalAmount    = lockedSeats.stream().mapToDouble(ShowSeat::getPrice).sum();
        double convenienceFee = Math.round(totalAmount * CONVENIENCE_FEE_PERCENT * 100.0) / 100.0;
        double finalAmount    = Math.round((totalAmount + convenienceFee) * 100.0) / 100.0;

        Booking booking = Booking.builder()
                .bookingReference(generateBookingReference())
                .user(user).show(show).showSeatIds(showSeatIds)
                .totalAmount(totalAmount).convenienceFee(convenienceFee)
                .finalAmount(finalAmount).status(Booking.BookingStatus.PENDING)
                .bookedAt(LocalDateTime.now()).sessionId(sessionId)
                .build();

        Booking saved = bookingRepository.save(booking);
        lockedSeats.forEach(ss -> ss.setBookingId(saved.getId()));
        showSeatRepository.saveAll(lockedSeats);

        log.info("Booking initiated: {} | Amount: ₹{}", saved.getBookingReference(), finalAmount);
        return mapToDto(saved);
    }

    @Override
    @Transactional
    public PaymentResponseDto processPayment(PaymentRequestDto request) {
        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (booking.getStatus() != Booking.BookingStatus.PENDING)
            throw new BookingException("Booking is not PENDING: " + booking.getStatus());
        if (!booking.getSessionId().equals(request.getSessionId()))
            throw new BookingException("Invalid session for this booking");

        List<ShowSeat> bookedSeats = showSeatRepository.findAllById(booking.getShowSeatIds());
        if (bookedSeats.stream().anyMatch(ShowSeat::isLockExpired)) {
            booking.setStatus(Booking.BookingStatus.EXPIRED);
            bookingRepository.save(booking);
            notifyObservers(booking, "EXPIRED");
            throw new SeatNotAvailableException("Seat reservation expired. Please start over.");
        }

        PaymentStrategy strategy = paymentStrategyFactory.getStrategy(request.getPaymentMethod());
        if (!strategy.validatePaymentDetails(request))
            throw new PaymentException("Invalid payment details for: " + request.getPaymentMethod());

        request.setAmount(booking.getFinalAmount());

        Payment payment = Payment.builder()
                .booking(booking).amount(booking.getFinalAmount())
                .currency("INR").method(request.getPaymentMethod())
                .status(Payment.PaymentStatus.PENDING)
                .initiatedAt(LocalDateTime.now()).build();

        PaymentResponseDto gatewayResponse = strategy.processPayment(request);

        payment.setTransactionId(gatewayResponse.getTransactionId());
        payment.setStatus(gatewayResponse.getStatus());
        payment.setGatewayResponse(gatewayResponse.getGatewayResponse());
        payment.setCompletedAt(LocalDateTime.now());
        if (!gatewayResponse.isSuccess()) payment.setFailureReason(gatewayResponse.getFailureReason());
        paymentRepository.save(payment);

        if (gatewayResponse.isSuccess()) {
            booking.setStatus(Booking.BookingStatus.CONFIRMED);
            bookingRepository.save(booking);
            bookedSeats.forEach(s -> {
                s.setStatus(ShowSeat.SeatStatus.BOOKED);
                s.setLockedBySessionId(null);
                s.setLockExpiresAt(null);
            });
            showSeatRepository.saveAll(bookedSeats);
            notifyObservers(booking, "CONFIRMED");
            log.info("Booking CONFIRMED: {} | TxnId: {}", booking.getBookingReference(), gatewayResponse.getTransactionId());
        }

        gatewayResponse.setBookingReference(booking.getBookingReference());
        gatewayResponse.setAmountPaid(booking.getFinalAmount());
        return gatewayResponse;
    }

    @Override
    @Transactional(readOnly = true)
    public BookingDto getBooking(Long id) {
        return mapToDto(bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + id)));
    }

    @Override
    @Transactional(readOnly = true)
    public BookingDto getBookingByReference(String ref) {
        return mapToDto(bookingRepository.findByBookingReference(ref)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + ref)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingDto> getUserBookings(Long userId) {
        return bookingRepository.findByUserId(userId).stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void cancelBooking(Long bookingId, String sessionId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        if (!booking.getSessionId().equals(sessionId))
            throw new BookingException("Unauthorized cancellation attempt");

        booking.setStatus(Booking.BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        List<ShowSeat> seats = showSeatRepository.findAllById(booking.getShowSeatIds());
        seats.forEach(s -> {
            s.setStatus(ShowSeat.SeatStatus.AVAILABLE);
            s.setLockedBySessionId(null);
            s.setLockExpiresAt(null);
            s.setBookingId(null);
        });
        showSeatRepository.saveAll(seats);
        notifyObservers(booking, "CANCELLED");
        log.info("Booking CANCELLED: {}", booking.getBookingReference());
    }

    private void notifyObservers(Booking booking, String event) {
        for (BookingObserver observer : observers) {
            try {
                switch (event) {
                    case "CONFIRMED" -> observer.onBookingConfirmed(booking);
                    case "CANCELLED" -> observer.onBookingCancelled(booking);
                    case "EXPIRED"   -> observer.onBookingExpired(booking);
                }
            } catch (Exception e) {
                log.error("Observer {} failed for {}: {}", observer.getClass().getSimpleName(), event, e.getMessage());
            }
        }
    }

    private String generateBookingReference() {
        String ts  = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMddHHmm"));
        String rnd = String.format("%04d", new Random().nextInt(10000));
        return BOOKING_REF_PREFIX + ts + rnd;
    }

    private BookingDto mapToDto(Booking b) {
        List<String> seatCodes = showSeatRepository.findAllById(b.getShowSeatIds())
                .stream().map(ss -> ss.getSeat().getSeatCode()).collect(Collectors.toList());
        Payment payment = paymentRepository.findByBookingId(b.getId()).orElse(null);
        return BookingDto.builder()
                .id(b.getId()).bookingReference(b.getBookingReference())
                .showId(b.getShow().getId()).movieTitle(b.getShow().getMovie().getTitle())
                .theatreName(b.getShow().getScreen().getTheatre().getName())
                .showDate(b.getShow().getShowDate().toString())
                .showTime(b.getShow().getStartTime().toString())
                .screenName(b.getShow().getScreen().getName())
                .seatCodes(seatCodes).totalAmount(b.getTotalAmount())
                .convenienceFee(b.getConvenienceFee()).finalAmount(b.getFinalAmount())
                .status(b.getStatus()).bookedAt(b.getBookedAt())
                .userName(b.getUser().getName()).userEmail(b.getUser().getEmail())
                .paymentStatus(payment != null ? payment.getStatus().name() : null)
                .transactionId(payment != null ? payment.getTransactionId() : null)
                .build();
    }
}
