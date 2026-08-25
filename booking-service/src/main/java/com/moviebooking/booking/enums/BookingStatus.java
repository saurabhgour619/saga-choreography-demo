package com.moviebooking.booking.enums;

/**
 * Booking status enumeration representing the state of a booking.
 * Follows the state machine pattern for booking lifecycle.
 */
public enum BookingStatus {
    /**
     * Initial state when booking is created.
     */
    PENDING,

    /**
     * Booking confirmed after successful payment.
     */
    CONFIRMED,

    /**
     * Booking failed due to seat unavailability or payment failure.
     */
    FAILED,

    /**
     * Booking cancelled by user.
     */
    CANCELLED
}
