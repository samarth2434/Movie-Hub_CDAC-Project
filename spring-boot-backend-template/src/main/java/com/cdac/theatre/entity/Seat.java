package com.cdac.theatre.entity;

import com.cdac.common.enums.SeatType;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity
@Table(
    name = "seats",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_seats_screen_row_number",
        columnNames = {"screen_id", "seat_row", "seat_number"}
    )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "seat_id")
    private Long seatId;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "screen_id", nullable = false,
                foreignKey = @ForeignKey(name = "fk_seats_screen"))
    private Screen screen;

    @NotBlank
    @Column(name = "seat_row", nullable = false, length = 5)
    private String seatRow;          // e.g. "A", "B", "AA"

    @Min(1)
    @Column(name = "seat_number", nullable = false)
    private Integer seatNumber;      // e.g. 1, 2, 3

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "seat_type", nullable = false, length = 20)
    private SeatType seatType;
}
