package com.moviebooking.seat.repository;

import com.moviebooking.seat.entity.Seat;
import com.moviebooking.seat.enums.SeatStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Seat entity.
 * Implements pessimistic locking to prevent concurrent booking conflicts.
 */
@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {

    /**
     * Find seats by movie ID and status.
     */
    List<Seat> findByMovieIdAndStatus(String movieId, SeatStatus status);

    /**
     * Find all seats for a movie.
     */
    List<Seat> findByMovieId(String movieId);

    /**
     * Find seats by booking ID.
     */
    List<Seat> findByBookingId(Long bookingId);

    /**
     * Find seat by movie ID and seat number with pessimistic write lock.
     * Prevents concurrent updates to the same seat.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Seat s WHERE s.movieId = :movieId AND s.seatNumber = :seatNumber")
    Optional<Seat> findByMovieIdAndSeatNumberWithLock(
            @Param("movieId") String movieId,
            @Param("seatNumber") String seatNumber
    );

    /**
     * Find seat by movie ID and seat number.
     */
    Optional<Seat> findByMovieIdAndSeatNumber(String movieId, String seatNumber);

    /**
     * Check if seat exists and is available.
     */
    boolean existsByMovieIdAndSeatNumberAndStatus(String movieId, String seatNumber, SeatStatus status);
}
