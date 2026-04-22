package com.cinematix.dto;

import com.cinematix.entity.Show;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ShowDto {
    private Long id;
    private Long movieId;
    private String movieTitle;
    private Long screenId;
    private String screenName;
    private Long theatreId;
    private String theatreName;
    private String theatreAddress;
    private String city;
    private LocalDate showDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String language;
    private Show.ShowFormat format;
    private Show.ShowStatus status;
    private Long availableSeats;
}
