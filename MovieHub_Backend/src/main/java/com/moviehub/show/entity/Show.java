package com.moviehub.show.entity;

import com.moviehub.movie.entity.Movie;
import com.moviehub.theatre.entity.Screen;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
    name = "shows",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_shows_screen_date_starttime",
        columnNames = {"screen_id", "show_date", "start_time"}
    )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Show {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "show_id")
    private Long showId;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "movie_id", nullable = false,
                foreignKey = @ForeignKey(name = "fk_shows_movie"))
    private Movie movie;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "screen_id", nullable = false,
                foreignKey = @ForeignKey(name = "fk_shows_screen"))
    private Screen screen;

    @NotNull
    @Column(name = "show_date", nullable = false)
    private LocalDate showDate;

    @NotNull
    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @NotNull
    @DecimalMin("0.0")
    @Column(name = "base_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal basePrice;

    @Min(0)
    @Column(name = "available_seats")
    private Integer availableSeats;

    @OneToMany(mappedBy = "show", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ShowSeat> showSeats = new ArrayList<>();
}
