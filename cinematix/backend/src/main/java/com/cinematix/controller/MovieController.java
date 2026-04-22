package com.cinematix.controller;

import com.cinematix.dto.*;
import com.cinematix.service.MovieService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/movies")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class MovieController {

    private final MovieService movieService;

    @GetMapping("/now-showing")
    public ResponseEntity<ApiResponse<List<MovieDto>>> getNowShowing() {
        return ResponseEntity.ok(ApiResponse.success(movieService.getAllNowShowing()));
    }

    @GetMapping("/upcoming")
    public ResponseEntity<ApiResponse<List<MovieDto>>> getUpcoming() {
        return ResponseEntity.ok(ApiResponse.success(movieService.getAllUpcoming()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MovieDto>> getMovie(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(movieService.getMovie(id)));
    }

    @GetMapping("/{id}/shows")
    public ResponseEntity<ApiResponse<List<ShowDto>>> getShows(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) String city) {
        return ResponseEntity.ok(ApiResponse.success(movieService.getShowsForMovie(id, date, city)));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<MovieDto>>> search(@RequestParam String q) {
        return ResponseEntity.ok(ApiResponse.success(movieService.searchMovies(q)));
    }
}
