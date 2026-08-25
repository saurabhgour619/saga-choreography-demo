package com.moviebooking.seat.exception;

/**
 * Custom exception for seat not found scenarios.
 */
public class SeatNotFoundException extends RuntimeException {

    public SeatNotFoundException(String message) {
        super(message);
    }

    public SeatNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
