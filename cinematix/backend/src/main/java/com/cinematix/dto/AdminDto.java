package com.cinematix.dto;

import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class AdminDto {
    private Long totalMovies;
    private Long totalTheatres;
    private Long totalBookings;
    private Long totalUsers;
    private Double totalRevenue;
    private Long confirmedBookings;
    private Long cancelledBookings;
}
