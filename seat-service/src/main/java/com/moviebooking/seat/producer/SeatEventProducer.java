package com.moviebooking.seat.producer;

import com.moviebooking.seat.event.SeatReleasedEvent;
import com.moviebooking.seat.event.SeatReservationFailedEvent;
import com.moviebooking.seat.event.SeatReservedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

/**
 * Kafka producer for publishing seat events.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SeatEventProducer {

    private static final String SEAT_RESERVED_TOPIC = "seat-reserved";
    private static final String SEAT_RESERVATION_FAILED_TOPIC = "seat-reservation-failed";
    private static final String SEAT_RELEASED_TOPIC = "seat-released";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * Publish SeatReservedEvent to Kafka.
     */
    public void publishSeatReservedEvent(SeatReservedEvent event) {
        log.info("Publishing SeatReservedEvent for booking ID: {}", event.getBookingId());

        CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(
                SEAT_RESERVED_TOPIC,
                event.getBookingId().toString(),
                event
        );

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Successfully published SeatReservedEvent for booking ID: {} to partition: {}",
                        event.getBookingId(),
                        result.getRecordMetadata().partition());
            } else {
                log.error("Failed to publish SeatReservedEvent for booking ID: {}",
                        event.getBookingId(), ex);
            }
        });
    }

    /**
     * Publish SeatReservationFailedEvent to Kafka.
     */
    public void publishSeatReservationFailedEvent(SeatReservationFailedEvent event) {
        log.info("Publishing SeatReservationFailedEvent for booking ID: {}", event.getBookingId());

        CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(
                SEAT_RESERVATION_FAILED_TOPIC,
                event.getBookingId().toString(),
                event
        );

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Successfully published SeatReservationFailedEvent for booking ID: {}",
                        event.getBookingId());
            } else {
                log.error("Failed to publish SeatReservationFailedEvent for booking ID: {}",
                        event.getBookingId(), ex);
            }
        });
    }

    /**
     * Publish SeatReleasedEvent to Kafka.
     */
    public void publishSeatReleasedEvent(SeatReleasedEvent event) {
        log.info("Publishing SeatReleasedEvent for booking ID: {}", event.getBookingId());

        CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(
                SEAT_RELEASED_TOPIC,
                event.getBookingId().toString(),
                event
        );

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Successfully published SeatReleasedEvent for booking ID: {}",
                        event.getBookingId());
            } else {
                log.error("Failed to publish SeatReleasedEvent for booking ID: {}",
                        event.getBookingId(), ex);
            }
        });
    }
}
