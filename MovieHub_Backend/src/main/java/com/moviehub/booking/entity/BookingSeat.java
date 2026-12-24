package com.moviehub.booking.entity;

import com.moviehub.show.entity.ShowSeat;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity
@Table(
    name = "booking_seats",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_booking_seats_show_seat",
        columnNames = "show_seat_id"
    )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false,
                foreignKey = @ForeignKey(name = "fk_booking_seats_booking"))
    private Booking booking;

    @NotNull
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "show_seat_id", nullable = false, unique = true,
                foreignKey = @ForeignKey(name = "fk_booking_seats_show_seat"))
    private ShowSeat showSeat;
}
