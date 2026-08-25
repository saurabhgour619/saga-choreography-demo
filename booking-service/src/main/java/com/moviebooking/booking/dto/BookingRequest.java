package com.moviebooking.booking.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO for creating a new booking request.
 * Implements Bean Validation for input validation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingRequest {

    @NotBlank(message = "Movie ID is required")
    @Size(max = 50, message = "Movie ID must not exceed 50 characters")
    private String movieId;

    @NotEmpty(message = "At least one seat must be selected")
    @Size(min = 1, max = 10, message = "You can book between 1 and 10 seats")
    private List<@NotBlank(message = "Seat number cannot be blank") String> seatNumbers;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
    @DecimalMax(value = "10000.00", message = "Amount must not exceed 10000")
    @Digits(integer = 8, fraction = 2, message = "Amount must have maximum 8 integer digits and 2 decimal places")
    private BigDecimal amount;
}
