package com.moviebooking.seat.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Event published when seats are successfully reserved.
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

    public static SeatReservedEvent from(Long bookingId, String movieId, List<String> seatNumbers, BigDecimal amount) {
        return SeatReservedEvent.builder()
                .bookingId(bookingId)
                .movieId(movieId)
                .seatNumbers(seatNumbers)
                .amount(amount)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
