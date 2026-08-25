package com.moviebooking.seat.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Event consumed when payment fails.
 * Triggers seat release compensation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentFailedEvent {

    private Long paymentId;
    private Long bookingId;
    private BigDecimal amount;
    private String reason;
    private LocalDateTime timestamp;
}
