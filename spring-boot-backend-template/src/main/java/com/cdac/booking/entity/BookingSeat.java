package com.cdac.booking.entity;

import com.cdac.show.entity.ShowSeat;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity
@Table(
    name = "booking_seats",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_booking_seats_show_seat",
        columnNames = "show_seat_id"          // one show_seat can belong to only one booking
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

    // Unique constraint ensures one show_seat maps to exactly one booking
    @NotNull
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "show_seat_id", nullable = false, unique = true,
                foreignKey = @ForeignKey(name = "fk_booking_seats_show_seat"))
    private ShowSeat showSeat;
}
