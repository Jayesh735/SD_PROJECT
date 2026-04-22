package com.cinematix.dto;

import com.cinematix.entity.Booking;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class BookingDto {
    private Long id;
    private String bookingReference;
    private Long showId;
    private String movieTitle;
    private String theatreName;
    private String showDate;
    private String showTime;
    private String screenName;
    private List<String> seatCodes;
    private Double totalAmount;
    private Double convenienceFee;
    private Double finalAmount;
    private Booking.BookingStatus status;
    private LocalDateTime bookedAt;
    private String paymentStatus;
    private String transactionId;
    private String userName;
    private String userEmail;
}
