package com.cinematix.observer;

import com.cinematix.entity.Booking;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * AnalyticsObserver - tracks booking events for business insights.
 * SYSTEM DESIGN: In production, this would push events to Kafka,
 * which feeds into a data warehouse (BigQuery/Redshift) for dashboards.
 */
@Slf4j
@Component
public class AnalyticsObserver implements BookingObserver {

    @Override
    public void onBookingConfirmed(Booking booking) {
        log.info("[ANALYTICS] BOOKING_CONFIRMED | movie={} | theatre={} | seats={} | revenue=₹{}",
                booking.getShow().getMovie().getTitle(),
                booking.getShow().getScreen().getTheatre().getName(),
                booking.getShowSeatIds().size(),
                booking.getFinalAmount());
        // In production: kafkaTemplate.send("booking-events", buildEvent(booking));
    }

    @Override
    public void onBookingCancelled(Booking booking) {
        log.info("[ANALYTICS] BOOKING_CANCELLED | bookingRef={} | revenue_lost=₹{}",
                booking.getBookingReference(), booking.getFinalAmount());
    }

    @Override
    public void onBookingExpired(Booking booking) {
        log.info("[ANALYTICS] BOOKING_EXPIRED | bookingRef={} | seats_released={}",
                booking.getBookingReference(), booking.getShowSeatIds().size());
    }
}
