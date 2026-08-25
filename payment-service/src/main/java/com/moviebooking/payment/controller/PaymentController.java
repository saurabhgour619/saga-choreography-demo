package com.moviebooking.payment.controller;

import com.moviebooking.payment.dto.PaymentResponse;
import com.moviebooking.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for payment operations.
 */
@Slf4j
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Tag(name = "Payment Management", description = "APIs for managing payment transactions")
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * Get payment by ID.
     */
    @GetMapping("/{id}")
    @Operation(
            summary = "Get payment by ID",
            description = "Retrieves payment details by payment ID"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Payment found"),
            @ApiResponse(responseCode = "404", description = "Payment not found")
    })
    public ResponseEntity<PaymentResponse> getPaymentById(
            @Parameter(description = "Payment ID", required = true)
            @PathVariable Long id
    ) {
        log.info("REST request to get payment with ID: {}", id);

        PaymentResponse response = paymentService.getPaymentById(id);

        return ResponseEntity.ok(response);
    }

    /**
     * Get payment by booking ID.
     */
    @GetMapping("/booking/{bookingId}")
    @Operation(
            summary = "Get payment by booking ID",
            description = "Retrieves payment details by booking ID"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Payment found"),
            @ApiResponse(responseCode = "404", description = "Payment not found")
    })
    public ResponseEntity<PaymentResponse> getPaymentByBookingId(
            @Parameter(description = "Booking ID", required = true)
            @PathVariable Long bookingId
    ) {
        log.info("REST request to get payment for booking ID: {}", bookingId);

        PaymentResponse response = paymentService.getPaymentByBookingId(bookingId);

        return ResponseEntity.ok(response);
    }
}
