package com.moviebooking.booking.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Event consumed by booking service when seats are successfully reserved.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeatReservedEvent {

    private Long bookingId;
    private String movieId;
    private List<String> seatNumbers;
    private BigDecimal amount;
    private LocalDateTime timestamp;
}
