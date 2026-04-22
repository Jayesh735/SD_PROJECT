package com.cinematix.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Entity
@Table(name = "shows")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Show {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "screen_id", nullable = false)
    private Screen screen;

    private LocalDate showDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String language;

    @Enumerated(EnumType.STRING)
    private ShowFormat format;

    @Enumerated(EnumType.STRING)
    private ShowStatus status;

    @OneToMany(mappedBy = "show", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ShowSeat> showSeats;

    public enum ShowFormat { TWO_D, THREE_D, IMAX, FOUR_DX, DOLBY_ATMOS }
    public enum ShowStatus  { ACTIVE, CANCELLED, HOUSEFULL, COMPLETED }
}
