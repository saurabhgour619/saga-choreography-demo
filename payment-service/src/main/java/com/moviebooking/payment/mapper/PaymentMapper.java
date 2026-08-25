package com.moviebooking.payment.mapper;

import com.moviebooking.payment.dto.PaymentResponse;
import com.moviebooking.payment.entity.Payment;
import org.springframework.stereotype.Component;

/**
 * Mapper for converting between Payment entity and DTOs.
 */
@Component
public class PaymentMapper {

    /**
     * Convert Payment entity to PaymentResponse DTO.
     */
    public PaymentResponse toResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .bookingId(payment.getBookingId())
                .amount(payment.getAmount())
                .status(payment.getStatus())
                .transactionId(payment.getTransactionId())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
    }
}
