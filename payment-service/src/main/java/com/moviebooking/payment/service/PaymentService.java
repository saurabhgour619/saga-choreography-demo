package com.moviebooking.payment.service;

import com.moviebooking.payment.dto.PaymentResponse;
import com.moviebooking.payment.entity.Payment;
import com.moviebooking.payment.enums.PaymentStatus;
import com.moviebooking.payment.event.PaymentCompletedEvent;
import com.moviebooking.payment.event.PaymentFailedEvent;
import com.moviebooking.payment.event.SeatReservedEvent;
import com.moviebooking.payment.exception.PaymentAlreadyExistsException;
import com.moviebooking.payment.exception.PaymentNotFoundException;
import com.moviebooking.payment.mapper.PaymentMapper;
import com.moviebooking.payment.producer.PaymentEventProducer;
import com.moviebooking.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Service layer for payment operations.
 * Implements payment processing and saga choreography.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;
    private final PaymentEventProducer eventProducer;

    @Value("${payment.failure-threshold:1000.00}")
    private BigDecimal failureThreshold;

    @Value("${payment.processing-delay-ms:500}")
    private long processingDelayMs;

    /**
     * Get payment by ID.
     */
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(Long id) {
        log.info("Fetching payment with ID: {}", id);

        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found with ID: " + id));

        return paymentMapper.toResponse(payment);
    }

    /**
     * Get payment by booking ID.
     */
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByBookingId(Long bookingId) {
        log.info("Fetching payment for booking ID: {}", bookingId);

        Payment payment = paymentRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new PaymentNotFoundException(
                        "Payment not found for booking ID: " + bookingId));

        return paymentMapper.toResponse(payment);
    }

    /**
     * Handle seat reserved event - process payment.
     */
    @Transactional
    public void handleSeatReserved(SeatReservedEvent event) {
        log.info("Handling seat reserved event for booking ID: {} with amount: {}",
                event.getBookingId(), event.getAmount());

        // Check for duplicate payment
        if (paymentRepository.existsByBookingId(event.getBookingId())) {
            log.warn("Payment already exists for booking ID: {} - skipping duplicate event",
                    event.getBookingId());
            return;
        }

        // Create payment record
        Payment payment = Payment.builder()
                .bookingId(event.getBookingId())
                .amount(event.getAmount())
                .status(PaymentStatus.PENDING)
                .build();

        payment = paymentRepository.save(payment);
        log.info("Payment record created with ID: {} for booking ID: {}",
                payment.getId(), event.getBookingId());

        try {
            // Simulate payment processing delay
            Thread.sleep(processingDelayMs);

            // Process payment
            boolean paymentSuccess = processPayment(event.getAmount());

            if (paymentSuccess) {
                // Payment successful
                String transactionId = generateTransactionId();
                payment.markAsSuccess(transactionId);
                paymentRepository.save(payment);

                log.info("Payment successful for booking ID: {} with transaction ID: {}",
                        event.getBookingId(), transactionId);

                // Publish success event
                PaymentCompletedEvent successEvent = PaymentCompletedEvent.from(
                        payment.getId(),
                        event.getBookingId(),
                        event.getAmount(),
                        transactionId
                );
                eventProducer.publishPaymentCompletedEvent(successEvent);
            } else {
                // Payment failed
                payment.markAsFailed();
                paymentRepository.save(payment);

                String reason = "Payment amount exceeds threshold";
                log.warn("Payment failed for booking ID: {} - {}",
                        event.getBookingId(), reason);

                // Publish failure event
                PaymentFailedEvent failureEvent = PaymentFailedEvent.from(
                        payment.getId(),
                        event.getBookingId(),
                        event.getAmount(),
                        reason
                );
                eventProducer.publishPaymentFailedEvent(failureEvent);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Payment processing interrupted for booking ID: {}", event.getBookingId());

            payment.markAsFailed();
            paymentRepository.save(payment);

            PaymentFailedEvent failureEvent = PaymentFailedEvent.from(
                    payment.getId(),
                    event.getBookingId(),
                    event.getAmount(),
                    "Payment processing interrupted"
            );
            eventProducer.publishPaymentFailedEvent(failureEvent);
        } catch (Exception ex) {
            log.error("Error processing payment for booking ID: {}", event.getBookingId(), ex);

            payment.markAsFailed();
            paymentRepository.save(payment);

            PaymentFailedEvent failureEvent = PaymentFailedEvent.from(
                    payment.getId(),
                    event.getBookingId(),
                    event.getAmount(),
                    "Internal error: " + ex.getMessage()
            );
            eventProducer.publishPaymentFailedEvent(failureEvent);
        }
    }

    /**
     * Simulate payment processing.
     * Fails if amount exceeds threshold (configurable).
     */
    private boolean processPayment(BigDecimal amount) {
        log.info("Processing payment with amount: {} (threshold: {})", amount, failureThreshold);

        // Business rule: Payment fails if amount exceeds threshold
        if (amount.compareTo(failureThreshold) > 0) {
            log.warn("Payment amount {} exceeds threshold {}", amount, failureThreshold);
            return false;
        }

        // Simulate successful payment
        log.info("Payment processing successful");
        return true;
    }

    /**
     * Generate unique transaction ID.
     */
    private String generateTransactionId() {
        return "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
