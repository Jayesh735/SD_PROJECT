package com.cinematix.dto;

import com.cinematix.entity.Movie;
import lombok.*;
import java.time.LocalDate;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class MovieDto {
    private Long id;
    private String title;
    private String description;
    private String genre;
    private String language;
    private Integer durationMinutes;
    private String posterUrl;
    private String trailerUrl;
    private Double imdbScore;
    private LocalDate releaseDate;
    private Movie.MovieStatus status;
}
