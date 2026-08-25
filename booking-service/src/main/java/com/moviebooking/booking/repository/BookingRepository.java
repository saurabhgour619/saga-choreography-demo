package com.moviebooking.booking.repository;

import com.moviebooking.booking.entity.Booking;
import com.moviebooking.booking.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Booking entity.
 * Extends JpaRepository for CRUD operations.
 */
@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    /**
     * Find all bookings by movie ID.
     */
    List<Booking> findByMovieId(String movieId);

    /**
     * Find all bookings by status.
     */
    List<Booking> findByStatus(BookingStatus status);

    /**
     * Find booking by ID and status.
     */
    Optional<Booking> findByIdAndStatus(Long id, BookingStatus status);

    /**
     * Check if booking exists by ID and status.
     */
    boolean existsByIdAndStatus(Long id, BookingStatus status);
}
