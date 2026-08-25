package com.moviebooking.payment.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Event published when payment is completed successfully.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentCompletedEvent {

    private Long paymentId;
    private Long bookingId;
    private BigDecimal amount;
    private String transactionId;
    private LocalDateTime timestamp;

    public static PaymentCompletedEvent from(Long paymentId, Long bookingId, BigDecimal amount, String transactionId) {
        return PaymentCompletedEvent.builder()
                .paymentId(paymentId)
                .bookingId(bookingId)
                .amount(amount)
                .transactionId(transactionId)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
