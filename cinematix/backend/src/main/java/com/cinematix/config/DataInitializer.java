package com.cinematix.config;

import com.cinematix.entity.*;
import com.cinematix.repository.*;
import com.cinematix.strategy.PricingStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final MovieRepository movieRepository;
    private final TheatreRepository theatreRepository;
    private final ScreenRepository screenRepository;
    private final SeatRepository seatRepository;
    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final UserRepository userRepository;
    private final PricingStrategy pricingStrategy;

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Seeding MovieTicket database...");
        seedUsers();
        List<Movie> movies = seedMovies();
        List<Theatre> theatres = seedTheatres();
        seedShowsAndSeats(movies, theatres);
        log.info("Database seeding complete!");
    }

    private void seedUsers() {
        userRepository.save(User.builder().name("Rahul Sharma").email("rahul@example.com")
                .phone("9876543210").passwordHash("password123").role(User.UserRole.CUSTOMER).build());
        userRepository.save(User.builder().name("Priya Singh").email("priya@example.com")
                .phone("9876543211").passwordHash("password123").role(User.UserRole.CUSTOMER).build());
        userRepository.save(User.builder().name("Admin User").email("admin@movieticket.com")
                .phone("9876543200").passwordHash("admin123").role(User.UserRole.ADMIN).build());
    }

    private List<Movie> seedMovies() {
        List<Movie> movies = new ArrayList<>();

        movies.add(movieRepository.save(Movie.builder()
                .title("Kalki 2898 AD")
                .description("A futuristic mythological sci-fi epic set in 2898 AD, reimagining the Kalki avatar prophecy in a dystopian world ruled by a supreme villain.")
                .genre("Sci-Fi, Action, Mythology").language("Hindi").durationMinutes(181)
                .imdbScore(7.6).posterUrl("https://images.unsplash.com/photo-1518676590629-3dcbd9c5a5c9?w=400")
                .releaseDate(LocalDate.now().minusDays(10)).status(Movie.MovieStatus.NOW_SHOWING).build()));

        movies.add(movieRepository.save(Movie.builder()
                .title("Stree 2")
                .description("The spirit returns — but this time, it is not alone. The residents of Chanderi must face a terrifying new supernatural horror that threatens them all.")
                .genre("Horror, Comedy").language("Hindi").durationMinutes(144)
                .imdbScore(8.2).posterUrl("https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=400")
                .releaseDate(LocalDate.now().minusDays(5)).status(Movie.MovieStatus.NOW_SHOWING).build()));

        movies.add(movieRepository.save(Movie.builder()
                .title("Pushpa 2: The Rule")
                .description("Pushpa Raj tightens his iron grip on the red sandalwood smuggling empire while facing enemies determined to bring him down at any cost.")
                .genre("Action, Drama, Thriller").language("Hindi").durationMinutes(195)
                .imdbScore(7.9).posterUrl("https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=400")
                .releaseDate(LocalDate.now().minusDays(3)).status(Movie.MovieStatus.NOW_SHOWING).build()));

        movies.add(movieRepository.save(Movie.builder()
                .title("Devara Part 2")
                .description("A fearsome coastal king's legacy continues as his son must face enemies more dangerous than ever before in this action-packed sequel.")
                .genre("Action, Drama").language("Hindi").durationMinutes(165)
                .imdbScore(7.1).posterUrl("https://images.unsplash.com/photo-1574267432553-4b4628081c31?w=400")
                .releaseDate(LocalDate.now().plusDays(14)).status(Movie.MovieStatus.UPCOMING).build()));

        movies.add(movieRepository.save(Movie.builder()
                .title("Fighter 2")
                .description("India's top aerial warriors return for a high-octane combat mission spanning continents, testing their courage and brotherhood to the limit.")
                .genre("Action, Drama").language("Hindi").durationMinutes(162)
                .imdbScore(7.3).posterUrl("https://images.unsplash.com/photo-1592478411213-6153e4ebc07d?w=400")
                .releaseDate(LocalDate.now().plusDays(30)).status(Movie.MovieStatus.UPCOMING).build()));

        return movies;
    }

    private List<Theatre> seedTheatres() {
        List<Theatre> theatres = new ArrayList<>();

        Theatre pvr = theatreRepository.save(Theatre.builder()
                .name("PVR Cinemas - Phoenix Mall").address("Phoenix Mall, Nagar Road")
                .city("Pune").state("Maharashtra").pincode("411014").totalScreens(8).build());
        theatres.add(pvr);

        Theatre inox = theatreRepository.save(Theatre.builder()
                .name("INOX - Baner").address("Balewadi High Street, Baner")
                .city("Pune").state("Maharashtra").pincode("411045").totalScreens(5).build());
        theatres.add(inox);

        Theatre cinepolis = theatreRepository.save(Theatre.builder()
                .name("Cinépolis - Seasons Mall").address("Seasons Mall, Magarpatta City")
                .city("Pune").state("Maharashtra").pincode("411028").totalScreens(6).build());
        theatres.add(cinepolis);

        return theatres;
    }

    private void seedShowsAndSeats(List<Movie> movies, List<Theatre> theatres) {
        Theatre pvr   = theatres.get(0);
        Theatre inox  = theatres.get(1);

        Screen pvrImax = screenRepository.save(Screen.builder().name("Screen 1 - IMAX").theatre(pvr)
                .screenType(Screen.ScreenType.IMAX).totalRows(10).totalColumns(12).totalSeats(120).build());
        Screen pvrStd  = screenRepository.save(Screen.builder().name("Screen 2 - Standard").theatre(pvr)
                .screenType(Screen.ScreenType.STANDARD).totalRows(8).totalColumns(10).totalSeats(80).build());
        Screen inoxDolby = screenRepository.save(Screen.builder().name("Audi 1 - Dolby").theatre(inox)
                .screenType(Screen.ScreenType.DOLBY).totalRows(9).totalColumns(11).totalSeats(99).build());

        createSeatsForScreen(pvrImax, 10, 12);
        createSeatsForScreen(pvrStd,  8,  10);
        createSeatsForScreen(inoxDolby, 9, 11);

        LocalDate today    = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);

        // Kalki - PVR IMAX
        makeShow(movies.get(0), pvrImax, today,    LocalTime.of(10,0),  LocalTime.of(13,1),  Show.ShowFormat.IMAX,        "Hindi");
        makeShow(movies.get(0), pvrImax, today,    LocalTime.of(14,30), LocalTime.of(17,31), Show.ShowFormat.IMAX,        "Hindi");
        makeShow(movies.get(0), pvrImax, today,    LocalTime.of(19,0),  LocalTime.of(22,1),  Show.ShowFormat.IMAX,        "Hindi");
        makeShow(movies.get(0), pvrImax, tomorrow, LocalTime.of(10,0),  LocalTime.of(13,1),  Show.ShowFormat.IMAX,        "Hindi");

        // Stree 2 - PVR Standard
        makeShow(movies.get(1), pvrStd,  today,    LocalTime.of(11,0),  LocalTime.of(13,24), Show.ShowFormat.TWO_D,       "Hindi");
        makeShow(movies.get(1), pvrStd,  today,    LocalTime.of(15,30), LocalTime.of(17,54), Show.ShowFormat.TWO_D,       "Hindi");
        makeShow(movies.get(1), pvrStd,  today,    LocalTime.of(20,0),  LocalTime.of(22,24), Show.ShowFormat.TWO_D,       "Hindi");

        // Pushpa 2 - INOX Dolby
        makeShow(movies.get(2), inoxDolby, today,    LocalTime.of(9,30),  LocalTime.of(12,45), Show.ShowFormat.DOLBY_ATMOS, "Hindi");
        makeShow(movies.get(2), inoxDolby, today,    LocalTime.of(18,0),  LocalTime.of(21,15), Show.ShowFormat.DOLBY_ATMOS, "Hindi");
        makeShow(movies.get(2), inoxDolby, tomorrow, LocalTime.of(12,0),  LocalTime.of(15,15), Show.ShowFormat.DOLBY_ATMOS, "Hindi");
    }

    private void createSeatsForScreen(Screen screen, int rows, int cols) {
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
    }

    private void makeShow(Movie movie, Screen screen, LocalDate date,
                          LocalTime start, LocalTime end, Show.ShowFormat format, String lang) {
        Show show = showRepository.save(Show.builder()
                .movie(movie).screen(screen).showDate(date).startTime(start).endTime(end)
                .language(lang).format(format).status(Show.ShowStatus.ACTIVE).build());

        List<Seat> seats = seatRepository.findByScreenIdOrderByRowLabelAscSeatNumberAsc(screen.getId());
        List<ShowSeat> showSeats = new ArrayList<>();
        for (Seat seat : seats) {
            double price = pricingStrategy.calculatePrice(seat, show);
            showSeats.add(ShowSeat.builder().show(show).seat(seat)
                    .status(ShowSeat.SeatStatus.AVAILABLE).price(price).build());
        }
        showSeatRepository.saveAll(showSeats);
    }
}
