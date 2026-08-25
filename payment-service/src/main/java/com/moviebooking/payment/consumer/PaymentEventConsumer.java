package com.moviebooking.payment.consumer;

import com.moviebooking.payment.event.SeatReservedEvent;
import com.moviebooking.payment.service.PaymentService;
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
public class PaymentEventConsumer {

    private final PaymentService paymentService;

    /**
     * Handle SeatReservedEvent.
     * Processes payment when seats are reserved.
     */
    @KafkaListener(
            topics = "seat-reserved",
            groupId = "payment-service-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void handleSeatReserved(
            @Payload SeatReservedEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset
    ) {
        log.info("Received SeatReservedEvent for booking ID: {} from partition: {} offset: {}",
                event.getBookingId(), partition, offset);

        try {
            paymentService.handleSeatReserved(event);
            log.info("Successfully processed SeatReservedEvent for booking ID: {}",
                    event.getBookingId());
        } catch (Exception ex) {
            log.error("Error processing SeatReservedEvent for booking ID: {}",
                    event.getBookingId(), ex);
            throw ex;
        }
    }
}
