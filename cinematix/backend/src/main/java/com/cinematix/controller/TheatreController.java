package com.cinematix.controller;

import com.cinematix.dto.*;
import com.cinematix.entity.*;
import com.cinematix.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/theatres")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TheatreController {

    private final TheatreRepository theatreRepository;
    private final ScreenRepository screenRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<TheatreDto>>> getAll() {
        List<TheatreDto> list = theatreRepository.findAll().stream().map(t ->
            TheatreDto.builder().id(t.getId()).name(t.getName()).address(t.getAddress())
                .city(t.getCity()).state(t.getState()).pincode(t.getPincode())
                .totalScreens(t.getTotalScreens()).build()
        ).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(list));
    }

    @GetMapping("/cities")
    public ResponseEntity<ApiResponse<List<String>>> getCities() {
        List<String> cities = theatreRepository.findAll().stream()
                .map(Theatre::getCity).distinct().sorted().collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(cities));
    }

    @GetMapping("/{id}/screens")
    public ResponseEntity<ApiResponse<List<ScreenDto>>> getScreens(@PathVariable Long id) {
        List<ScreenDto> screens = screenRepository.findByTheatreId(id).stream().map(s ->
            ScreenDto.builder().id(s.getId()).name(s.getName())
                .theatreId(s.getTheatre().getId()).theatreName(s.getTheatre().getName())
                .totalRows(s.getTotalRows()).totalColumns(s.getTotalColumns())
                .totalSeats(s.getTotalSeats()).screenType(s.getScreenType().name()).build()
        ).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(screens));
    }
}
