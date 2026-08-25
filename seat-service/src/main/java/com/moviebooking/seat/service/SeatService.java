package com.moviebooking.seat.service;

import com.moviebooking.seat.dto.SeatResponse;
import com.moviebooking.seat.entity.Seat;
import com.moviebooking.seat.enums.SeatStatus;
import com.moviebooking.seat.event.*;
import com.moviebooking.seat.exception.SeatAlreadyReservedException;
import com.moviebooking.seat.exception.SeatNotFoundException;
import com.moviebooking.seat.mapper.SeatMapper;
import com.moviebooking.seat.producer.SeatEventProducer;
import com.moviebooking.seat.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for seat operations.
 * Implements business logic and saga choreography.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SeatService {

    private final SeatRepository seatRepository;
    private final SeatMapper seatMapper;
    private final SeatEventProducer eventProducer;

    /**
     * Get available seats for a movie.
     */
    @Transactional(readOnly = true)
    public List<SeatResponse> getAvailableSeats(String movieId) {
        log.info("Fetching available seats for movie: {}", movieId);

        List<Seat> seats = seatRepository.findByMovieIdAndStatus(movieId, SeatStatus.AVAILABLE);

        return seats.stream()
                .map(seatMapper::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get all seats for a movie.
     */
    @Transactional(readOnly = true)
    public List<SeatResponse> getAllSeats(String movieId) {
        log.info("Fetching all seats for movie: {}", movieId);

        List<Seat> seats = seatRepository.findByMovieId(movieId);

        return seats.stream()
                .map(seatMapper::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Handle booking created event - reserve seats.
     * Uses pessimistic locking to prevent concurrent booking conflicts.
     */
    @Transactional
    public void handleBookingCreated(BookingCreatedEvent event) {
        log.info("Handling booking created for booking ID: {} with seats: {}",
                event.getBookingId(), event.getSeatNumbers());

        try {
            // Reserve each seat with pessimistic lock
            List<Seat> reservedSeats = new ArrayList<>();
            for (String seatNumber : event.getSeatNumbers()) {
                Seat seat = seatRepository.findByMovieIdAndSeatNumberWithLock(
                        event.getMovieId(), seatNumber
                ).orElseThrow(() -> new SeatNotFoundException(
                        "Seat not found: " + seatNumber + " for movie: " + event.getMovieId()));

                if (!seat.isAvailable()) {
                    // Rollback: Release already reserved seats
                    reservedSeats.forEach(Seat::release);
                    seatRepository.saveAll(reservedSeats);

                    String reason = "Seat " + seatNumber + " is already reserved";
                    log.warn("Seat reservation failed for booking ID: {} - {}",
                            event.getBookingId(), reason);

                    // Publish failure event
                    SeatReservationFailedEvent failureEvent = SeatReservationFailedEvent.from(
                            event.getBookingId(),
                            event.getMovieId(),
                            event.getSeatNumbers(),
                            reason
                    );
                    eventProducer.publishSeatReservationFailedEvent(failureEvent);
                    return;
                }

                seat.reserve(event.getBookingId());
                reservedSeats.add(seat);
            }

            // Save all reserved seats
            seatRepository.saveAll(reservedSeats);

            log.info("Successfully reserved {} seats for booking ID: {}",
                    reservedSeats.size(), event.getBookingId());

            // Publish success event
            SeatReservedEvent successEvent = SeatReservedEvent.from(
                    event.getBookingId(),
                    event.getMovieId(),
                    event.getSeatNumbers(),
                    event.getAmount()
            );
            eventProducer.publishSeatReservedEvent(successEvent);

        } catch (Exception ex) {
            log.error("Error reserving seats for booking ID: {}", event.getBookingId(), ex);

            // Publish failure event
            SeatReservationFailedEvent failureEvent = SeatReservationFailedEvent.from(
                    event.getBookingId(),
                    event.getMovieId(),
                    event.getSeatNumbers(),
                    "Internal error: " + ex.getMessage()
            );
            eventProducer.publishSeatReservationFailedEvent(failureEvent);
        }
    }

    /**
     * Handle payment failed event - release reserved seats (compensation).
     */
    @Transactional
    public void handlePaymentFailed(PaymentFailedEvent event) {
        log.info("Handling payment failure for booking ID: {} - releasing seats",
                event.getBookingId());

        List<Seat> seats = seatRepository.findByBookingId(event.getBookingId());

        if (seats.isEmpty()) {
            log.warn("No seats found for booking ID: {} - possibly already released",
                    event.getBookingId());
            return;
        }

        // Release seats
        List<String> releasedSeatNumbers = new ArrayList<>();
        String movieId = null;

        for (Seat seat : seats) {
            if (movieId == null) {
                movieId = seat.getMovieId();
            }
            seat.release();
            releasedSeatNumbers.add(seat.getSeatNumber());
        }

        seatRepository.saveAll(seats);

        log.info("Released {} seats for booking ID: {}", seats.size(), event.getBookingId());

        // Publish seat released event
        SeatReleasedEvent releasedEvent = SeatReleasedEvent.from(
                event.getBookingId(),
                movieId,
                releasedSeatNumbers,
                "Payment failed: " + event.getReason()
        );
        eventProducer.publishSeatReleasedEvent(releasedEvent);
    }
}
