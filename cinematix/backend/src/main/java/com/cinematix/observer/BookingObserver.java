package com.cinematix.observer;

import com.cinematix.entity.Booking;

/**
 * BookingObserver - Observer Pattern (Behavioral)
 *
 * SOLID - OCP: New observers (push notification, analytics, CRM)
 * can be added without modifying BookingService.
 *
 * SOLID - DIP: BookingService depends on this abstraction,
 * not on concrete EmailService or SmsService.
 *
 * SYSTEM DESIGN: In a distributed system, these observers would
 * publish to a message queue (Kafka/RabbitMQ) instead of direct calls.
 * This decouples booking from notification delivery.
 */
public interface BookingObserver {
    void onBookingConfirmed(Booking booking);
    void onBookingCancelled(Booking booking);
    void onBookingExpired(Booking booking);
}
