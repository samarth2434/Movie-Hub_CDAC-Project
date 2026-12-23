package com.cdac.movie.entity;

import com.cdac.common.enums.MovieStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "movies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Movie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "movie_id")
    private Long movieId;

    @NotBlank
    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @NotBlank
    @Column(name = "genre", nullable = false, length = 100)
    private String genre;

    @NotBlank
    @Column(name = "language", nullable = false, length = 50)
    private String language;

    @Min(1)
    @Column(name = "duration_min", nullable = false)
    private Integer durationMin;

    @Column(name = "release_date")
    private LocalDate releaseDate;

    // BigDecimal allows precision+scale on DECIMAL column (e.g. 8.5, 10.0)
    @DecimalMin("0.0")
    @DecimalMax("10.0")
    @Column(name = "rating", precision = 3, scale = 1)
    private BigDecimal rating;

    @Column(name = "poster_url", length = 500)
    private String posterUrl;

    @Column(name = "synopsis", columnDefinition = "TEXT")
    private String synopsis;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private MovieStatus status;
}
