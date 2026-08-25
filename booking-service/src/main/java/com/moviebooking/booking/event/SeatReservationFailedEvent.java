package com.moviebooking.booking.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Event consumed when seat reservation fails.
 * Triggers compensation in booking service.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeatReservationFailedEvent {

    private Long bookingId;
    private String movieId;
    private List<String> seatNumbers;
    private String reason;
    private LocalDateTime timestamp;
}
