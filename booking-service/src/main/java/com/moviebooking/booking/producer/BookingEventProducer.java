package com.moviebooking.booking.producer;

import com.moviebooking.booking.event.BookingCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

/**
 * Kafka producer for publishing booking events.
 * Implements asynchronous event publishing with error handling.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BookingEventProducer {

    private static final String BOOKING_CREATED_TOPIC = "booking-created";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * Publish BookingCreatedEvent to Kafka.
     * Uses asynchronous sending with callback for error handling.
     */
    public void publishBookingCreatedEvent(BookingCreatedEvent event) {
        log.info("Publishing BookingCreatedEvent for booking ID: {}", event.getBookingId());

        CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(
                BOOKING_CREATED_TOPIC,
                event.getBookingId().toString(),
                event
        );

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Successfully published BookingCreatedEvent for booking ID: {} to partition: {}",
                        event.getBookingId(),
                        result.getRecordMetadata().partition());
            } else {
                log.error("Failed to publish BookingCreatedEvent for booking ID: {}",
                        event.getBookingId(), ex);
            }
        });
    }
}
