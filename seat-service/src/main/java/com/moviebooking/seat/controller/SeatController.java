package com.moviebooking.seat.controller;

import com.moviebooking.seat.dto.SeatResponse;
import com.moviebooking.seat.service.SeatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for seat operations.
 */
@Slf4j
@RestController
@RequestMapping("/api/seats")
@RequiredArgsConstructor
@Tag(name = "Seat Management", description = "APIs for managing seat reservations")
public class SeatController {

    private final SeatService seatService;

    /**
     * Get available seats for a movie.
     */
    @GetMapping("/{movieId}")
    @Operation(
            summary = "Get available seats",
            description = "Retrieves all available seats for a specific movie"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Seats retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Movie not found")
    })
    public ResponseEntity<List<SeatResponse>> getAvailableSeats(
            @Parameter(description = "Movie ID", required = true)
            @PathVariable String movieId
    ) {
        log.info("REST request to get available seats for movie: {}", movieId);

        List<SeatResponse> seats = seatService.getAvailableSeats(movieId);

        return ResponseEntity.ok(seats);
    }

    /**
     * Get all seats for a movie.
     */
    @GetMapping("/{movieId}/all")
    @Operation(
            summary = "Get all seats",
            description = "Retrieves all seats (available and reserved) for a specific movie"
    )
    @ApiResponse(responseCode = "200", description = "Seats retrieved successfully")
    public ResponseEntity<List<SeatResponse>> getAllSeats(
            @Parameter(description = "Movie ID", required = true)
            @PathVariable String movieId
    ) {
        log.info("REST request to get all seats for movie: {}", movieId);

        List<SeatResponse> seats = seatService.getAllSeats(movieId);

        return ResponseEntity.ok(seats);
    }
}
