package com.cinematix.controller;

import com.cinematix.dto.*;
import com.cinematix.entity.*;
import com.cinematix.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AdminController {

    private final MovieRepository    movieRepository;
    private final TheatreRepository  theatreRepository;
    private final ScreenRepository   screenRepository;
    private final SeatRepository     seatRepository;
    private final ShowRepository     showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final BookingRepository  bookingRepository;
    private final UserRepository     userRepository;
    private final PaymentRepository  paymentRepository;

    // ── DASHBOARD ──────────────────────────────────────────────────────────────
    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<AdminDto>> getDashboard() {
        Double rev = bookingRepository.sumRevenue();
        return ok(AdminDto.builder()
                .totalMovies(movieRepository.count())
                .totalTheatres(theatreRepository.count())
                .totalBookings(bookingRepository.count())
                .totalUsers(userRepository.count())
                .totalRevenue(rev != null ? rev : 0.0)
                .confirmedBookings(bookingRepository.countByStatus(Booking.BookingStatus.CONFIRMED))
                .cancelledBookings(bookingRepository.countByStatus(Booking.BookingStatus.CANCELLED))
                .build());
    }

    // ── MOVIES ─────────────────────────────────────────────────────────────────
    @GetMapping("/movies")
    public ResponseEntity<ApiResponse<List<MovieDto>>> getMovies() {
        return ok(movieRepository.findAll().stream().map(this::toMovieDto).collect(Collectors.toList()));
    }

    @PostMapping("/movies")
    public ResponseEntity<ApiResponse<MovieDto>> createMovie(@RequestBody Map<String,Object> b) {
        // Parse releaseDate safely
        String releaseDateStr = s(b,"releaseDate");
        LocalDate releaseDate = (releaseDateStr != null && !releaseDateStr.isBlank())
                ? LocalDate.parse(releaseDateStr) : LocalDate.now();

        Movie m = Movie.builder()
                .title(s(b,"title"))
                .description(s(b,"description"))
                .genre(s(b,"genre"))
                .language(s(b,"language") != null ? s(b,"language") : "Hindi")
                .durationMinutes(iOrNull(b,"durationMinutes"))
                .posterUrl(s(b,"posterUrl"))
                .trailerUrl(s(b,"trailerUrl"))
                .imdbScore(dOrNull(b,"imdbScore"))
                .releaseDate(releaseDate)
                .status(enumVal(b,"status", Movie.MovieStatus.class, Movie.MovieStatus.NOW_SHOWING))
                .build();

        if (m.getTitle() == null || m.getTitle().isBlank()) {
            throw new RuntimeException("Title is required");
        }

        return ok(toMovieDto(movieRepository.save(m)), "Movie created successfully!");
    }

    @PutMapping("/movies/{id}")
    public ResponseEntity<ApiResponse<MovieDto>> updateMovie(@PathVariable Long id, @RequestBody Map<String,Object> b) {
        Movie m = movieRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Movie not found: " + id));

        if (s(b,"title") != null)       m.setTitle(s(b,"title"));
        if (s(b,"description") != null) m.setDescription(s(b,"description"));
        if (s(b,"genre") != null)       m.setGenre(s(b,"genre"));
        if (s(b,"language") != null)    m.setLanguage(s(b,"language"));
        if (iOrNull(b,"durationMinutes") != null) m.setDurationMinutes(iOrNull(b,"durationMinutes"));
        if (s(b,"posterUrl") != null)   m.setPosterUrl(s(b,"posterUrl"));
        if (s(b,"trailerUrl") != null)  m.setTrailerUrl(s(b,"trailerUrl"));
        if (dOrNull(b,"imdbScore") != null) m.setImdbScore(dOrNull(b,"imdbScore"));
        if (b.containsKey("status"))    m.setStatus(enumVal(b,"status", Movie.MovieStatus.class, m.getStatus()));
        if (s(b,"releaseDate") != null) m.setReleaseDate(LocalDate.parse(s(b,"releaseDate")));

        return ok(toMovieDto(movieRepository.save(m)), "Movie updated!");
    }

    @DeleteMapping("/movies/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteMovie(@PathVariable Long id) {
        movieRepository.deleteById(id);
        return ok(null, "Movie deleted!");
    }

    // ── THEATRES ───────────────────────────────────────────────────────────────
    @GetMapping("/theatres")
    public ResponseEntity<ApiResponse<List<TheatreDto>>> getTheatres() {
        return ok(theatreRepository.findAll().stream().map(this::toTheatreDto).collect(Collectors.toList()));
    }

    @PostMapping("/theatres")
    public ResponseEntity<ApiResponse<TheatreDto>> createTheatre(@RequestBody Map<String,Object> b) {
        if (s(b,"name") == null || s(b,"name").isBlank())
            throw new RuntimeException("Theatre name is required");
        Theatre t = Theatre.builder()
                .name(s(b,"name")).address(s(b,"address"))
                .city(s(b,"city")).state(s(b,"state")).pincode(s(b,"pincode"))
                .totalScreens(iOrNull(b,"totalScreens") != null ? iOrNull(b,"totalScreens") : 1)
                .build();
        return ok(toTheatreDto(theatreRepository.save(t)), "Theatre created!");
    }

    @PutMapping("/theatres/{id}")
    public ResponseEntity<ApiResponse<TheatreDto>> updateTheatre(@PathVariable Long id, @RequestBody Map<String,Object> b) {
        Theatre t = theatreRepository.findById(id).orElseThrow(() -> new RuntimeException("Theatre not found"));
        if (s(b,"name") != null)    t.setName(s(b,"name"));
        if (s(b,"address") != null) t.setAddress(s(b,"address"));
        if (s(b,"city") != null)    t.setCity(s(b,"city"));
        if (s(b,"state") != null)   t.setState(s(b,"state"));
        if (s(b,"pincode") != null) t.setPincode(s(b,"pincode"));
        if (iOrNull(b,"totalScreens") != null) t.setTotalScreens(iOrNull(b,"totalScreens"));
        return ok(toTheatreDto(theatreRepository.save(t)), "Theatre updated!");
    }

    @DeleteMapping("/theatres/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTheatre(@PathVariable Long id) {
        theatreRepository.deleteById(id);
        return ok(null, "Theatre deleted!");
    }

    // ── SCREENS ────────────────────────────────────────────────────────────────
    @GetMapping("/screens")
    public ResponseEntity<ApiResponse<List<ScreenDto>>> getAllScreens() {
        return ok(screenRepository.findAll().stream().map(this::toScreenDto).collect(Collectors.toList()));
    }

    @GetMapping("/theatres/{theatreId}/screens")
    public ResponseEntity<ApiResponse<List<ScreenDto>>> getScreensByTheatre(@PathVariable Long theatreId) {
        return ok(screenRepository.findByTheatreId(theatreId).stream().map(this::toScreenDto).collect(Collectors.toList()));
    }

    @PostMapping("/screens")
    public ResponseEntity<ApiResponse<ScreenDto>> createScreen(@RequestBody Map<String,Object> b) {
        if (l(b,"theatreId") == 0) throw new RuntimeException("Theatre is required");
        if (s(b,"name") == null)   throw new RuntimeException("Screen name is required");

        Theatre theatre = theatreRepository.findById(l(b,"theatreId"))
                .orElseThrow(() -> new RuntimeException("Theatre not found"));

        int rows = i(b,"totalRows");  if (rows <= 0) rows = 8;
        int cols = i(b,"totalColumns"); if (cols <= 0) cols = 10;

        Screen screen = screenRepository.save(Screen.builder()
                .name(s(b,"name")).theatre(theatre)
                .totalRows(rows).totalColumns(cols).totalSeats(rows * cols)
                .screenType(enumVal(b,"screenType", Screen.ScreenType.class, Screen.ScreenType.STANDARD))
                .build());

        List<Seat> seats = new ArrayList<>();
        for (int r = 0; r < rows; r++) {
            String rowLabel = String.valueOf((char)('A' + r));
            for (int c = 1; c <= cols; c++) {
                Seat.SeatCategory cat = r < 2 ? Seat.SeatCategory.RECLINER
                        : r < 4 ? Seat.SeatCategory.PREMIUM
                        : r < 7 ? Seat.SeatCategory.EXECUTIVE
                        : Seat.SeatCategory.NORMAL;
                seats.add(Seat.builder().rowLabel(rowLabel).seatNumber(c)
                        .seatCode(rowLabel + c).category(cat).screen(screen).build());
            }
        }
        seatRepository.saveAll(seats);
        return ok(toScreenDto(screen), "Screen created with " + seats.size() + " seats!");
    }

    @DeleteMapping("/screens/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteScreen(@PathVariable Long id) {
        screenRepository.deleteById(id);
        return ok(null, "Screen deleted!");
    }

    // ── SHOWS ──────────────────────────────────────────────────────────────────
    @GetMapping("/shows")
    public ResponseEntity<ApiResponse<List<ShowDto>>> getShows() {
        return ok(showRepository.findAll().stream().map(this::toShowDto).collect(Collectors.toList()));
    }

    @PostMapping("/shows")
    public ResponseEntity<ApiResponse<ShowDto>> createShow(@RequestBody Map<String,Object> b) {
        if (l(b,"movieId") == 0)   throw new RuntimeException("Movie is required");
        if (l(b,"screenId") == 0)  throw new RuntimeException("Screen is required");
        if (s(b,"showDate") == null) throw new RuntimeException("Show date is required");
        if (s(b,"startTime") == null) throw new RuntimeException("Start time is required");

        Movie  movie  = movieRepository.findById(l(b,"movieId"))
                .orElseThrow(() -> new RuntimeException("Movie not found"));
        Screen screen = screenRepository.findById(l(b,"screenId"))
                .orElseThrow(() -> new RuntimeException("Screen not found"));

        String endTimeStr = s(b,"endTime");
        LocalTime endTime = (endTimeStr != null) ? LocalTime.parse(endTimeStr)
                : LocalTime.parse(s(b,"startTime")).plusMinutes(
                    movie.getDurationMinutes() != null ? movie.getDurationMinutes() : 120);

        Show show = showRepository.save(Show.builder()
                .movie(movie).screen(screen)
                .showDate(LocalDate.parse(s(b,"showDate")))
                .startTime(LocalTime.parse(s(b,"startTime")))
                .endTime(endTime)
                .language(s(b,"language") != null ? s(b,"language") : "Hindi")
                .format(enumVal(b,"format", Show.ShowFormat.class, Show.ShowFormat.TWO_D))
                .status(Show.ShowStatus.ACTIVE)
                .build());

        List<Seat> seats = seatRepository.findByScreenIdOrderByRowLabelAscSeatNumberAsc(screen.getId());
        if (seats.isEmpty()) throw new RuntimeException("No seats found for this screen. Add seats first.");

        List<ShowSeat> showSeats = seats.stream().map(seat -> {
            double price = switch (seat.getCategory()) {
                case RECLINER  -> 500.0;
                case PREMIUM   -> 350.0;
                case EXECUTIVE -> 250.0;
                default        -> 180.0;
            };
            return ShowSeat.builder().show(show).seat(seat)
                    .status(ShowSeat.SeatStatus.AVAILABLE).price(price).build();
        }).collect(Collectors.toList());
        showSeatRepository.saveAll(showSeats);

        return ok(toShowDto(show), "Show created with " + showSeats.size() + " seats!");
    }

    @PutMapping("/shows/{id}/status")
    public ResponseEntity<ApiResponse<ShowDto>> updateShowStatus(@PathVariable Long id, @RequestBody Map<String,Object> b) {
        Show show = showRepository.findById(id).orElseThrow(() -> new RuntimeException("Show not found"));
        show.setStatus(enumVal(b,"status", Show.ShowStatus.class, show.getStatus()));
        return ok(toShowDto(showRepository.save(show)), "Status updated!");
    }

    @DeleteMapping("/shows/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteShow(@PathVariable Long id) {
        showRepository.deleteById(id);
        return ok(null, "Show deleted!");
    }

    // ── USERS ──────────────────────────────────────────────────────────────────
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserDto>>> getUsers() {
        return ok(userRepository.findAll().stream().map(this::toUserDto).collect(Collectors.toList()));
    }

    @PostMapping("/users")
    public ResponseEntity<ApiResponse<UserDto>> createUser(@RequestBody Map<String,Object> b) {
        if (s(b,"email") == null) throw new RuntimeException("Email is required");
        if (s(b,"name")  == null) throw new RuntimeException("Name is required");
        if (userRepository.existsByEmail(s(b,"email")))
            throw new RuntimeException("Email already registered: " + s(b,"email"));

        User u = userRepository.save(User.builder()
                .name(s(b,"name")).email(s(b,"email")).phone(s(b,"phone"))
                .passwordHash(s(b,"password") != null ? s(b,"password") : "password123")
                .role(enumVal(b,"role", User.UserRole.class, User.UserRole.CUSTOMER))
                .build());
        return ok(toUserDto(u), "User created!");
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<ApiResponse<UserDto>> updateUser(@PathVariable Long id, @RequestBody Map<String,Object> b) {
        User u = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
        if (s(b,"name")  != null) u.setName(s(b,"name"));
        if (s(b,"phone") != null) u.setPhone(s(b,"phone"));
        if (b.containsKey("role")) u.setRole(enumVal(b,"role", User.UserRole.class, u.getRole()));
        // Only update password if explicitly provided and not blank
        String pw = s(b,"password");
        if (pw != null && !pw.isBlank()) u.setPasswordHash(pw);
        return ok(toUserDto(userRepository.save(u)), "User updated!");
    }

    @PutMapping("/users/{id}/role")
    public ResponseEntity<ApiResponse<UserDto>> updateRole(@PathVariable Long id, @RequestBody Map<String,Object> b) {
        User u = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
        u.setRole(enumVal(b,"role", User.UserRole.class, u.getRole()));
        return ok(toUserDto(userRepository.save(u)), "Role updated!");
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        userRepository.deleteById(id);
        return ok(null, "User deleted!");
    }

    // ── BOOKINGS ───────────────────────────────────────────────────────────────
    @GetMapping("/bookings")
    public ResponseEntity<ApiResponse<List<BookingDto>>> getBookings() {
        return ok(bookingRepository.findAll().stream().map(this::toBookingDto).collect(Collectors.toList()));
    }

    // ── MAPPERS ────────────────────────────────────────────────────────────────
    private MovieDto toMovieDto(Movie m) {
        return MovieDto.builder()
                .id(m.getId()).title(m.getTitle()).description(m.getDescription())
                .genre(m.getGenre()).language(m.getLanguage())
                .durationMinutes(m.getDurationMinutes())
                .posterUrl(m.getPosterUrl()).trailerUrl(m.getTrailerUrl())
                .imdbScore(m.getImdbScore()).releaseDate(m.getReleaseDate())
                .status(m.getStatus()).build();
    }

    private TheatreDto toTheatreDto(Theatre t) {
        return TheatreDto.builder().id(t.getId()).name(t.getName()).address(t.getAddress())
                .city(t.getCity()).state(t.getState()).pincode(t.getPincode())
                .totalScreens(t.getTotalScreens()).build();
    }

    private ScreenDto toScreenDto(Screen sc) {
        return ScreenDto.builder().id(sc.getId()).name(sc.getName())
                .theatreId(sc.getTheatre().getId()).theatreName(sc.getTheatre().getName())
                .totalRows(sc.getTotalRows()).totalColumns(sc.getTotalColumns())
                .totalSeats(sc.getTotalSeats()).screenType(sc.getScreenType().name()).build();
    }

    private ShowDto toShowDto(Show s) {
        Long avail = showSeatRepository.countAvailableByShowId(s.getId());
        return ShowDto.builder().id(s.getId())
                .movieId(s.getMovie().getId()).movieTitle(s.getMovie().getTitle())
                .screenId(s.getScreen().getId()).screenName(s.getScreen().getName())
                .theatreId(s.getScreen().getTheatre().getId())
                .theatreName(s.getScreen().getTheatre().getName())
                .theatreAddress(s.getScreen().getTheatre().getAddress())
                .city(s.getScreen().getTheatre().getCity())
                .showDate(s.getShowDate()).startTime(s.getStartTime()).endTime(s.getEndTime())
                .language(s.getLanguage()).format(s.getFormat()).status(s.getStatus())
                .availableSeats(avail != null ? avail : 0L).build();
    }

    private UserDto toUserDto(User u) {
        return UserDto.builder().id(u.getId()).name(u.getName())
                .email(u.getEmail()).phone(u.getPhone()).role(u.getRole()).build();
    }

    private BookingDto toBookingDto(Booking bk) {
        List<String> codes = showSeatRepository.findAllById(bk.getShowSeatIds())
                .stream().map(ss -> ss.getSeat().getSeatCode()).collect(Collectors.toList());
        Payment pmt = paymentRepository.findByBookingId(bk.getId()).orElse(null);
        return BookingDto.builder().id(bk.getId()).bookingReference(bk.getBookingReference())
                .showId(bk.getShow().getId()).movieTitle(bk.getShow().getMovie().getTitle())
                .theatreName(bk.getShow().getScreen().getTheatre().getName())
                .showDate(bk.getShow().getShowDate().toString())
                .showTime(bk.getShow().getStartTime().toString())
                .screenName(bk.getShow().getScreen().getName())
                .seatCodes(codes).totalAmount(bk.getTotalAmount())
                .convenienceFee(bk.getConvenienceFee()).finalAmount(bk.getFinalAmount())
                .status(bk.getStatus()).bookedAt(bk.getBookedAt())
                .userName(bk.getUser().getName()).userEmail(bk.getUser().getEmail())
                .paymentStatus(pmt != null ? pmt.getStatus().name() : null)
                .transactionId(pmt != null ? pmt.getTransactionId() : null).build();
    }

    // ── SAFE PARSERS ───────────────────────────────────────────────────────────
    // These handle null AND empty string safely — no NumberFormatException crashes

    /** Returns null if key missing or blank, trimmed string otherwise */
    private String s(Map<String,Object> b, String k) {
        Object v = b.get(k);
        if (v == null) return null;
        String str = v.toString().trim();
        return str.isEmpty() ? null : str;
    }

    /** Returns 0 if missing/blank/unparseable — never throws */
    private int i(Map<String,Object> b, String k) {
        Object v = b.get(k);
        if (v == null) return 0;
        String str = v.toString().trim();
        if (str.isEmpty()) return 0;
        try { return Integer.parseInt(str); } catch (NumberFormatException e) { return 0; }
    }

    /** Returns null if missing/blank — safe for optional int fields */
    private Integer iOrNull(Map<String,Object> b, String k) {
        Object v = b.get(k);
        if (v == null) return null;
        String str = v.toString().trim();
        if (str.isEmpty()) return null;
        try { return Integer.parseInt(str); } catch (NumberFormatException e) { return null; }
    }

    /** Returns 0L if missing/blank/unparseable */
    private long l(Map<String,Object> b, String k) {
        Object v = b.get(k);
        if (v == null) return 0L;
        String str = v.toString().trim();
        if (str.isEmpty()) return 0L;
        try { return Long.parseLong(str); } catch (NumberFormatException e) { return 0L; }
    }

    /** Returns null if missing/blank — safe for optional double fields */
    private Double dOrNull(Map<String,Object> b, String k) {
        Object v = b.get(k);
        if (v == null) return null;
        String str = v.toString().trim();
        if (str.isEmpty()) return null;
        try { return Double.parseDouble(str); } catch (NumberFormatException e) { return null; }
    }

    /** Safe enum parse with fallback default */
    private <E extends Enum<E>> E enumVal(Map<String,Object> b, String k, Class<E> cls, E def) {
        try {
            String v = s(b, k);
            return (v != null && !v.isBlank()) ? Enum.valueOf(cls, v) : def;
        } catch (Exception e) { return def; }
    }

    private <T> ResponseEntity<ApiResponse<T>> ok(T data) {
        return ResponseEntity.ok(ApiResponse.success(data));
    }
    private <T> ResponseEntity<ApiResponse<T>> ok(T data, String msg) {
        return ResponseEntity.ok(ApiResponse.success(data, msg));
    }
}
