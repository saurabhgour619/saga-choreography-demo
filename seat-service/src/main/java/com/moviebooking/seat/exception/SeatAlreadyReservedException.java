package com.moviebooking.seat.exception;

/**
 * Custom exception for seat already reserved scenarios.
 */
public class SeatAlreadyReservedException extends RuntimeException {

    public SeatAlreadyReservedException(String message) {
        super(message);
    }

    public SeatAlreadyReservedException(String message, Throwable cause) {
        super(message, cause);
    }
}
