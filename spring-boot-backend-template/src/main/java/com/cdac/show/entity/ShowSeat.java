package com.cdac.show.entity;

import com.cdac.common.enums.ShowSeatStatus;
import com.cdac.theatre.entity.Seat;
import com.cdac.user.entity.AppUser;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "show_seats",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_show_seats_show_seat",
        columnNames = {"show_id", "seat_id"}
    )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShowSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "show_seat_id")
    private Long showSeatId;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "show_id", nullable = false,
                foreignKey = @ForeignKey(name = "fk_show_seats_show"))
    private Show show;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seat_id", nullable = false,
                foreignKey = @ForeignKey(name = "fk_show_seats_seat"))
    private Seat seat;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 15)
    private ShowSeatStatus status;

    // The user who currently holds a temporary lock on this seat
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "locked_by_user",
                foreignKey = @ForeignKey(name = "fk_show_seats_locked_by"))
    private AppUser lockedByUser;

    @Column(name = "lock_expiry")
    private LocalDateTime lockExpiry;

    // Per-seat price (may differ from base_price due to SeatType multiplier)
    @NotNull
    @DecimalMin("0.0")
    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    // Optimistic locking — prevents two transactions from booking the same seat simultaneously
    @Version
    @Column(name = "version", nullable = false)
    private Integer version;
}
