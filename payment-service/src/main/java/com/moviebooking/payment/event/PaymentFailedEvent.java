package com.moviebooking.payment.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Event published when payment fails.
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

    public static PaymentFailedEvent from(Long paymentId, Long bookingId, BigDecimal amount, String reason) {
        return PaymentFailedEvent.builder()
                .paymentId(paymentId)
                .bookingId(bookingId)
                .amount(amount)
                .reason(reason)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
