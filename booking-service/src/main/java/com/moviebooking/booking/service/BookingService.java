package com.moviebooking.booking.service;

import com.moviebooking.booking.dto.BookingRequest;
import com.moviebooking.booking.dto.BookingResponse;
import com.moviebooking.booking.entity.Booking;
import com.moviebooking.booking.enums.BookingStatus;
import com.moviebooking.booking.event.*;
import com.moviebooking.booking.exception.BookingNotFoundException;
import com.moviebooking.booking.mapper.BookingMapper;
import com.moviebooking.booking.producer.BookingEventProducer;
import com.moviebooking.booking.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for booking operations.
 * Implements business logic and orchestrates saga choreography.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final BookingMapper bookingMapper;
    private final BookingEventProducer eventProducer;

    /**
     * Create a new booking and initiate saga.
     */
    @Transactional
    public BookingResponse createBooking(BookingRequest request) {
        log.info("Creating booking for movie: {} with seats: {}",
                request.getMovieId(), request.getSeatNumbers());

        // Create booking entity with PENDING status
        Booking booking = bookingMapper.toEntity(request);
        Booking savedBooking = bookingRepository.save(booking);

        log.info("Booking created with ID: {} and status: {}",
                savedBooking.getId(), savedBooking.getStatus());

        // Publish BookingCreatedEvent to start saga
        BookingCreatedEvent event = BookingCreatedEvent.from(
                savedBooking.getId(),
                savedBooking.getMovieId(),
                savedBooking.getSeatNumbers(),
                savedBooking.getAmount()
        );
        eventProducer.publishBookingCreatedEvent(event);

        return bookingMapper.toResponse(savedBooking);
    }

    /**
     * Get booking by ID.
     */
    @Transactional(readOnly = true)
    public BookingResponse getBookingById(Long id) {
        log.info("Fetching booking with ID: {}", id);

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found with ID: " + id));

        return bookingMapper.toResponse(booking);
    }

    /**
     * Get all bookings.
     */
    @Transactional(readOnly = true)
    public List<BookingResponse> getAllBookings() {
        log.info("Fetching all bookings");

        return bookingRepository.findAll()
                .stream()
                .map(bookingMapper::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Handle seat reservation failure - compensation transaction.
     */
    @Transactional
    public void handleSeatReservationFailed(SeatReservationFailedEvent event) {
        log.info("Handling seat reservation failure for booking ID: {}", event.getBookingId());

        Booking booking = bookingRepository.findById(event.getBookingId())
                .orElseThrow(() -> new BookingNotFoundException(
                        "Booking not found with ID: " + event.getBookingId()));

        // Idempotency check - only update if status is PENDING
        if (booking.getStatus() == BookingStatus.PENDING) {
            booking.updateStatus(BookingStatus.FAILED);
            bookingRepository.save(booking);
            log.info("Booking ID: {} marked as FAILED due to seat reservation failure",
                    event.getBookingId());
        } else {
            log.warn("Duplicate SeatReservationFailedEvent for booking ID: {} with status: {}",
                    event.getBookingId(), booking.getStatus());
        }
    }

    /**
     * Handle payment completion - confirm booking.
     */
    @Transactional
    public void handlePaymentCompleted(PaymentCompletedEvent event) {
        log.info("Handling payment completion for booking ID: {}", event.getBookingId());

        Booking booking = bookingRepository.findById(event.getBookingId())
                .orElseThrow(() -> new BookingNotFoundException(
                        "Booking not found with ID: " + event.getBookingId()));

        // Idempotency check
        if (booking.getStatus() == BookingStatus.PENDING) {
            booking.updateStatus(BookingStatus.CONFIRMED);
            bookingRepository.save(booking);
            log.info("Booking ID: {} marked as CONFIRMED after successful payment",
                    event.getBookingId());
        } else {
            log.warn("Duplicate PaymentCompletedEvent for booking ID: {} with status: {}",
                    event.getBookingId(), booking.getStatus());
        }
    }

    /**
     * Handle payment failure - compensation transaction.
     */
    @Transactional
    public void handlePaymentFailed(PaymentFailedEvent event) {
        log.info("Handling payment failure for booking ID: {}", event.getBookingId());

        Booking booking = bookingRepository.findById(event.getBookingId())
                .orElseThrow(() -> new BookingNotFoundException(
                        "Booking not found with ID: " + event.getBookingId()));

        // Idempotency check
        if (booking.getStatus() == BookingStatus.PENDING) {
            booking.updateStatus(BookingStatus.FAILED);
            bookingRepository.save(booking);
            log.info("Booking ID: {} marked as FAILED due to payment failure",
                    event.getBookingId());
        } else {
            log.warn("Duplicate PaymentFailedEvent for booking ID: {} with status: {}",
                    event.getBookingId(), booking.getStatus());
        }
    }
}
