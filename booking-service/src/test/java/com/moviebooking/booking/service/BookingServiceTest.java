package com.moviebooking.booking.service;

import com.moviebooking.booking.dto.BookingRequest;
import com.moviebooking.booking.dto.BookingResponse;
import com.moviebooking.booking.entity.Booking;
import com.moviebooking.booking.enums.BookingStatus;
import com.moviebooking.booking.event.PaymentCompletedEvent;
import com.moviebooking.booking.event.PaymentFailedEvent;
import com.moviebooking.booking.event.SeatReservationFailedEvent;
import com.moviebooking.booking.exception.BookingNotFoundException;
import com.moviebooking.booking.mapper.BookingMapper;
import com.moviebooking.booking.producer.BookingEventProducer;
import com.moviebooking.booking.repository.BookingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for BookingService.
 * Tests business logic and saga choreography.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Booking Service Unit Tests")
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private BookingMapper bookingMapper;

    @Mock
    private BookingEventProducer eventProducer;

    @InjectMocks
    private BookingService bookingService;

    private BookingRequest bookingRequest;
    private Booking booking;
    private BookingResponse bookingResponse;

    @BeforeEach
    void setUp() {
        bookingRequest = BookingRequest.builder()
                .movieId("MOV001")
                .seatNumbers(Arrays.asList("A1", "A2"))
                .amount(new BigDecimal("25.00"))
                .build();

        booking = Booking.builder()
                .id(1L)
                .movieId("MOV001")
                .seatNumbers(Arrays.asList("A1", "A2"))
                .amount(new BigDecimal("25.00"))
                .status(BookingStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        bookingResponse = BookingResponse.builder()
                .id(1L)
                .movieId("MOV001")
                .seatNumbers(Arrays.asList("A1", "A2"))
                .amount(new BigDecimal("25.00"))
                .status(BookingStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Should create booking successfully")
    void shouldCreateBookingSuccessfully() {
        // Given
        when(bookingMapper.toEntity(bookingRequest)).thenReturn(booking);
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);
        when(bookingMapper.toResponse(booking)).thenReturn(bookingResponse);

        // When
        BookingResponse result = bookingService.createBooking(bookingRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getStatus()).isEqualTo(BookingStatus.PENDING);
        verify(bookingRepository, times(1)).save(any(Booking.class));
        verify(eventProducer, times(1)).publishBookingCreatedEvent(any());
    }

    @Test
    @DisplayName("Should get booking by ID")
    void shouldGetBookingById() {
        // Given
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(bookingMapper.toResponse(booking)).thenReturn(bookingResponse);

        // When
        BookingResponse result = bookingService.getBookingById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        verify(bookingRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw exception when booking not found")
    void shouldThrowExceptionWhenBookingNotFound() {
        // Given
        when(bookingRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> bookingService.getBookingById(999L))
                .isInstanceOf(BookingNotFoundException.class)
                .hasMessageContaining("Booking not found with ID: 999");
    }

    @Test
    @DisplayName("Should handle seat reservation failure")
    void shouldHandleSeatReservationFailure() {
        // Given
        SeatReservationFailedEvent event = SeatReservationFailedEvent.builder()
                .bookingId(1L)
                .movieId("MOV001")
                .seatNumbers(Arrays.asList("A1", "A2"))
                .reason("Seats already reserved")
                .timestamp(LocalDateTime.now())
                .build();

        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        // When
        bookingService.handleSeatReservationFailed(event);

        // Then
        verify(bookingRepository, times(1)).save(any(Booking.class));
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.FAILED);
    }

    @Test
    @DisplayName("Should handle payment completion")
    void shouldHandlePaymentCompletion() {
        // Given
        PaymentCompletedEvent event = PaymentCompletedEvent.builder()
                .paymentId(1L)
                .bookingId(1L)
                .amount(new BigDecimal("25.00"))
                .transactionId("TXN123")
                .timestamp(LocalDateTime.now())
                .build();

        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        // When
        bookingService.handlePaymentCompleted(event);

        // Then
        verify(bookingRepository, times(1)).save(any(Booking.class));
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
    }

    @Test
    @DisplayName("Should handle payment failure")
    void shouldHandlePaymentFailure() {
        // Given
        PaymentFailedEvent event = PaymentFailedEvent.builder()
                .paymentId(1L)
                .bookingId(1L)
                .amount(new BigDecimal("25.00"))
                .reason("Insufficient funds")
                .timestamp(LocalDateTime.now())
                .build();

        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        // When
        bookingService.handlePaymentFailed(event);

        // Then
        verify(bookingRepository, times(1)).save(any(Booking.class));
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.FAILED);
    }

    @Test
    @DisplayName("Should handle duplicate event idempotently")
    void shouldHandleDuplicateEventIdempotently() {
        // Given - booking already confirmed
        booking.setStatus(BookingStatus.CONFIRMED);
        PaymentCompletedEvent event = PaymentCompletedEvent.builder()
                .paymentId(1L)
                .bookingId(1L)
                .amount(new BigDecimal("25.00"))
                .transactionId("TXN123")
                .timestamp(LocalDateTime.now())
                .build();

        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

        // When
        bookingService.handlePaymentCompleted(event);

        // Then - should not update status again
        verify(bookingRepository, never()).save(any(Booking.class));
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
    }
}
