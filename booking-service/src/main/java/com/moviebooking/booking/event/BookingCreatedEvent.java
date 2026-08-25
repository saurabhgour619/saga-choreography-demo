package com.moviebooking.booking.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Domain event published when a booking is created.
 * Part of Event-Driven Architecture for Saga Choreography.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingCreatedEvent {

    private Long bookingId;
    private String movieId;
    private List<String> seatNumbers;
    private BigDecimal amount;
    private LocalDateTime timestamp;

    /**
     * Create event from booking details.
     */
    public static BookingCreatedEvent from(Long bookingId, String movieId, List<String> seatNumbers, BigDecimal amount) {
        return BookingCreatedEvent.builder()
                .bookingId(bookingId)
                .movieId(movieId)
                .seatNumbers(seatNumbers)
                .amount(amount)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
