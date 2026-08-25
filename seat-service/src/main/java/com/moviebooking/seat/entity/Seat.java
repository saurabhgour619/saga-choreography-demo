package com.moviebooking.seat.entity;

import com.moviebooking.seat.enums.SeatStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Seat entity representing a movie theater seat.
 */
@Entity
@Table(
    name = "seats",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_movie_seat",
        columnNames = {"movie_id", "seat_number"}
    )
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50, name = "movie_id")
    private String movieId;

    @Column(nullable = false, length = 10, name = "seat_number")
    private String seatNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SeatStatus status;

    @Column(name = "booking_id")
    private Long bookingId;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Business method to reserve seat.
     */
    public void reserve(Long bookingId) {
        this.status = SeatStatus.RESERVED;
        this.bookingId = bookingId;
    }

    /**
     * Business method to release seat.
     */
    public void release() {
        this.status = SeatStatus.AVAILABLE;
        this.bookingId = null;
    }

    /**
     * Check if seat is available.
     */
    public boolean isAvailable() {
        return this.status == SeatStatus.AVAILABLE;
    }
}
