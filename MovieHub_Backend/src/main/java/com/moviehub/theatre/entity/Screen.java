package com.moviehub.theatre.entity;

import com.moviehub.show.entity.Show;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
    name = "screens",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_screens_theatre_name",
        columnNames = {"theatre_id", "screen_name"}
    )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Screen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "screen_id")
    private Long screenId;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "theatre_id", nullable = false,
                foreignKey = @ForeignKey(name = "fk_screens_theatre"))
    private Theatre theatre;

    @NotBlank
    @Column(name = "screen_name", nullable = false, length = 50)
    private String screenName;

    @Min(1)
    @Column(name = "seat_rows", nullable = false)
    private Integer seatRows;

    @Min(1)
    @Column(name = "seat_cols", nullable = false)
    private Integer seatCols;

    @OneToMany(mappedBy = "screen", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Seat> seats = new ArrayList<>();

    @OneToMany(mappedBy = "screen", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Show> shows = new ArrayList<>();
}
