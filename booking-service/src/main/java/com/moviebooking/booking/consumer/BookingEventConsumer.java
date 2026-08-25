package com.moviebooking.booking.consumer;

import com.moviebooking.booking.event.PaymentCompletedEvent;
import com.moviebooking.booking.event.PaymentFailedEvent;
import com.moviebooking.booking.event.SeatReservationFailedEvent;
import com.moviebooking.booking.service.BookingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/**
 * Kafka consumer for handling saga events.
 * Implements idempotent event processing to handle duplicate events.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BookingEventConsumer {

    private final BookingService bookingService;

    /**
     * Handle SeatReservationFailedEvent.
     * Marks booking as FAILED when seats cannot be reserved.
     */
    @KafkaListener(
            topics = "seat-reservation-failed",
            groupId = "booking-service-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void handleSeatReservationFailed(
            @Payload SeatReservationFailedEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset
    ) {
        log.info("Received SeatReservationFailedEvent for booking ID: {} from partition: {} offset: {}",
                event.getBookingId(), partition, offset);

        try {
            bookingService.handleSeatReservationFailed(event);
            log.info("Successfully processed SeatReservationFailedEvent for booking ID: {}",
                    event.getBookingId());
        } catch (Exception ex) {
            log.error("Error processing SeatReservationFailedEvent for booking ID: {}",
                    event.getBookingId(), ex);
            throw ex; // Trigger retry mechanism
        }
    }

    /**
     * Handle PaymentCompletedEvent.
     * Confirms booking when payment succeeds.
     */
    @KafkaListener(
            topics = "payment-completed",
            groupId = "booking-service-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void handlePaymentCompleted(
            @Payload PaymentCompletedEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset
    ) {
        log.info("Received PaymentCompletedEvent for booking ID: {} from partition: {} offset: {}",
                event.getBookingId(), partition, offset);

        try {
            bookingService.handlePaymentCompleted(event);
            log.info("Successfully processed PaymentCompletedEvent for booking ID: {}",
                    event.getBookingId());
        } catch (Exception ex) {
            log.error("Error processing PaymentCompletedEvent for booking ID: {}",
                    event.getBookingId(), ex);
            throw ex;
        }
    }

    /**
     * Handle PaymentFailedEvent.
     * Marks booking as FAILED when payment fails.
     */
    @KafkaListener(
            topics = "payment-failed",
            groupId = "booking-service-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void handlePaymentFailed(
            @Payload PaymentFailedEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset
    ) {
        log.info("Received PaymentFailedEvent for booking ID: {} from partition: {} offset: {}",
                event.getBookingId(), partition, offset);

        try {
            bookingService.handlePaymentFailed(event);
            log.info("Successfully processed PaymentFailedEvent for booking ID: {}",
                    event.getBookingId());
        } catch (Exception ex) {
            log.error("Error processing PaymentFailedEvent for booking ID: {}",
                    event.getBookingId(), ex);
            throw ex;
        }
    }
}
