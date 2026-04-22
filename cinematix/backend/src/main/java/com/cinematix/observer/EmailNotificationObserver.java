package com.cinematix.observer;

import com.cinematix.entity.Booking;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * EmailNotificationObserver - sends confirmation emails.
 * In production: would use JavaMailSender or SendGrid API.
 */
@Slf4j
@Component
public class EmailNotificationObserver implements BookingObserver {

    @Override
    public void onBookingConfirmed(Booking booking) {
        log.info("[EMAIL] Sending booking confirmation to user: {} | Booking: {} | Amount: ₹{}",
                booking.getUser().getEmail(),
                booking.getBookingReference(),
                booking.getFinalAmount());
        // TODO: Integrate with email service (SendGrid / JavaMailSender)
        // emailService.sendConfirmation(booking.getUser().getEmail(), buildConfirmationEmail(booking));
    }

    @Override
    public void onBookingCancelled(Booking booking) {
        log.info("[EMAIL] Sending cancellation email to: {} | Booking: {}",
                booking.getUser().getEmail(),
                booking.getBookingReference());
    }

    @Override
    public void onBookingExpired(Booking booking) {
        log.info("[EMAIL] Payment expired for booking: {} - Sending timeout notification to: {}",
                booking.getBookingReference(),
                booking.getUser().getEmail());
    }
}
