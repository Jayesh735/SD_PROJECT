package com.cinematix.service.impl;

import com.cinematix.dto.MovieDto;
import com.cinematix.dto.ShowDto;
import com.cinematix.entity.Movie;
import com.cinematix.entity.Show;
import com.cinematix.exception.ResourceNotFoundException;
import com.cinematix.repository.*;
import com.cinematix.service.MovieService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MovieServiceImpl implements MovieService {

    private final MovieRepository movieRepository;
    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;

    @Override
    @Transactional(readOnly = true)
    public List<MovieDto> getAllNowShowing() {
        return movieRepository.findByStatus(Movie.MovieStatus.NOW_SHOWING)
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieDto> getAllUpcoming() {
        return movieRepository.findByStatus(Movie.MovieStatus.UPCOMING)
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public MovieDto getMovie(Long id) {
        return mapToDto(movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found: " + id)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShowDto> getShowsForMovie(Long movieId, LocalDate date, String city) {
        List<Show> shows = (city != null && !city.isBlank())
                ? showRepository.findByMovieAndDateAndCity(movieId, date, city)
                : showRepository.findByMovieIdAndDate(movieId, date);
        return shows.stream().map(this::mapShowToDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieDto> searchMovies(String query) {
        return movieRepository.searchMovies(query)
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    private MovieDto mapToDto(Movie m) {
        return MovieDto.builder().id(m.getId()).title(m.getTitle())
                .description(m.getDescription()).genre(m.getGenre())
                .language(m.getLanguage()).durationMinutes(m.getDurationMinutes())
                .posterUrl(m.getPosterUrl())
                .trailerUrl(m.getTrailerUrl()).imdbScore(m.getImdbScore())
                .releaseDate(m.getReleaseDate()).status(m.getStatus()).build();
    }

    private ShowDto mapShowToDto(Show s) {
        Long available = showSeatRepository.countAvailableByShowId(s.getId());
        return ShowDto.builder().id(s.getId())
                .movieId(s.getMovie().getId()).movieTitle(s.getMovie().getTitle())
                .screenId(s.getScreen().getId()).screenName(s.getScreen().getName())
                .theatreId(s.getScreen().getTheatre().getId())
                .theatreName(s.getScreen().getTheatre().getName())
                .theatreAddress(s.getScreen().getTheatre().getAddress())
                .city(s.getScreen().getTheatre().getCity())
                .showDate(s.getShowDate()).startTime(s.getStartTime())
                .endTime(s.getEndTime()).language(s.getLanguage())
                .format(s.getFormat()).status(s.getStatus())
                .availableSeats(available != null ? available : 0L).build();
    }
}
