package com.moviebooking.seat.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Event published when seats are released.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeatReleasedEvent {

    private Long bookingId;
    private String movieId;
    private List<String> seatNumbers;
    private String reason;
    private LocalDateTime timestamp;

    public static SeatReleasedEvent from(Long bookingId, String movieId, List<String> seatNumbers, String reason) {
        return SeatReleasedEvent.builder()
                .bookingId(bookingId)
                .movieId(movieId)
                .seatNumbers(seatNumbers)
                .reason(reason)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
