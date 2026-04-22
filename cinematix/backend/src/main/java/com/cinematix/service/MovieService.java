package com.cinematix.service;

import com.cinematix.dto.MovieDto;
import com.cinematix.dto.ShowDto;
import java.time.LocalDate;
import java.util.List;

public interface MovieService {
    List<MovieDto> getAllNowShowing();
    List<MovieDto> getAllUpcoming();
    MovieDto getMovie(Long id);
    List<ShowDto> getShowsForMovie(Long movieId, LocalDate date, String city);
    List<MovieDto> searchMovies(String query);
}
