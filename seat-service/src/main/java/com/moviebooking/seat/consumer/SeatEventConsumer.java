package com.moviebooking.seat.consumer;

import com.moviebooking.seat.event.BookingCreatedEvent;
import com.moviebooking.seat.event.PaymentFailedEvent;
import com.moviebooking.seat.service.SeatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/**
 * Kafka consumer for handling saga events.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SeatEventConsumer {

    private final SeatService seatService;

    /**
     * Handle BookingCreatedEvent.
     * Attempts to reserve seats for the booking.
     */
    @KafkaListener(
            topics = "booking-created",
            groupId = "seat-service-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void handleBookingCreated(
            @Payload BookingCreatedEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset
    ) {
        log.info("Received BookingCreatedEvent for booking ID: {} from partition: {} offset: {}",
                event.getBookingId(), partition, offset);

        try {
            seatService.handleBookingCreated(event);
            log.info("Successfully processed BookingCreatedEvent for booking ID: {}",
                    event.getBookingId());
        } catch (Exception ex) {
            log.error("Error processing BookingCreatedEvent for booking ID: {}",
                    event.getBookingId(), ex);
            throw ex;
        }
    }

    /**
     * Handle PaymentFailedEvent.
     * Releases reserved seats as compensation.
     */
    @KafkaListener(
            topics = "payment-failed",
            groupId = "seat-service-group",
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
            seatService.handlePaymentFailed(event);
            log.info("Successfully processed PaymentFailedEvent for booking ID: {}",
                    event.getBookingId());
        } catch (Exception ex) {
            log.error("Error processing PaymentFailedEvent for booking ID: {}",
                    event.getBookingId(), ex);
            throw ex;
        }
    }
}
