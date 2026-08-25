package com.moviebooking.payment.producer;

import com.moviebooking.payment.event.PaymentCompletedEvent;
import com.moviebooking.payment.event.PaymentFailedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

/**
 * Kafka producer for publishing payment events.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentEventProducer {

    private static final String PAYMENT_COMPLETED_TOPIC = "payment-completed";
    private static final String PAYMENT_FAILED_TOPIC = "payment-failed";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * Publish PaymentCompletedEvent to Kafka.
     */
    public void publishPaymentCompletedEvent(PaymentCompletedEvent event) {
        log.info("Publishing PaymentCompletedEvent for booking ID: {}", event.getBookingId());

        CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(
                PAYMENT_COMPLETED_TOPIC,
                event.getBookingId().toString(),
                event
        );

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Successfully published PaymentCompletedEvent for booking ID: {} to partition: {}",
                        event.getBookingId(),
                        result.getRecordMetadata().partition());
            } else {
                log.error("Failed to publish PaymentCompletedEvent for booking ID: {}",
                        event.getBookingId(), ex);
            }
        });
    }

    /**
     * Publish PaymentFailedEvent to Kafka.
     */
    public void publishPaymentFailedEvent(PaymentFailedEvent event) {
        log.info("Publishing PaymentFailedEvent for booking ID: {}", event.getBookingId());

        CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(
                PAYMENT_FAILED_TOPIC,
                event.getBookingId().toString(),
                event
        );

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Successfully published PaymentFailedEvent for booking ID: {}",
                        event.getBookingId());
            } else {
                log.error("Failed to publish PaymentFailedEvent for booking ID: {}",
                        event.getBookingId(), ex);
            }
        });
    }
}
