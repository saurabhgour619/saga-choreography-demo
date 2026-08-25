package com.moviebooking.booking.controller;

import com.moviebooking.booking.dto.BookingRequest;
import com.moviebooking.booking.dto.BookingResponse;
import com.moviebooking.booking.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for booking operations.
 * Implements RESTful API best practices.
 */
@Slf4j
@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@Tag(name = "Booking Management", description = "APIs for managing movie ticket bookings")
public class BookingController {

    private final BookingService bookingService;

    /**
     * Create a new booking.
     */
    @PostMapping
    @Operation(
            summary = "Create a new booking",
            description = "Creates a new movie ticket booking and initiates the saga workflow"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Booking created successfully",
                    content = @Content(schema = @Schema(implementation = BookingResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error"
            )
    })
    public ResponseEntity<BookingResponse> createBooking(
            @Valid @RequestBody BookingRequest request
    ) {
        log.info("REST request to create booking for movie: {}", request.getMovieId());

        BookingResponse response = bookingService.createBooking(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get booking by ID.
     */
    @GetMapping("/{id}")
    @Operation(
            summary = "Get booking by ID",
            description = "Retrieves booking details by booking ID"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Booking found",
                    content = @Content(schema = @Schema(implementation = BookingResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Booking not found"
            )
    })
    public ResponseEntity<BookingResponse> getBookingById(
            @Parameter(description = "Booking ID", required = true)
            @PathVariable Long id
    ) {
        log.info("REST request to get booking with ID: {}", id);

        BookingResponse response = bookingService.getBookingById(id);

        return ResponseEntity.ok(response);
    }

    /**
     * Get all bookings.
     */
    @GetMapping
    @Operation(
            summary = "Get all bookings",
            description = "Retrieves all movie ticket bookings"
    )
    @ApiResponse(
            responseCode = "200",
            description = "List of bookings retrieved successfully"
    )
    public ResponseEntity<List<BookingResponse>> getAllBookings() {
        log.info("REST request to get all bookings");

        List<BookingResponse> response = bookingService.getAllBookings();

        return ResponseEntity.ok(response);
    }
}
