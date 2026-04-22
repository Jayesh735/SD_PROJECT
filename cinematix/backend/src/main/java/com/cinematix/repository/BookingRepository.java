package com.cinematix.repository;

import com.cinematix.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    Optional<Booking> findByBookingReference(String reference);
    List<Booking> findByUserId(Long userId);
    List<Booking> findBySessionId(String sessionId);
    Optional<Booking> findBySessionIdAndStatus(String sessionId, Booking.BookingStatus status);
    long countByStatus(Booking.BookingStatus status);

    @Query("SELECT COALESCE(SUM(b.finalAmount), 0.0) FROM Booking b WHERE b.status = 'CONFIRMED'")
    Double sumRevenue();
}
