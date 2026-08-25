package com.moviebooking.payment.exception;

/**
 * Custom exception for payment already exists scenarios.
 */
public class PaymentAlreadyExistsException extends RuntimeException {

    public PaymentAlreadyExistsException(String message) {
        super(message);
    }

    public PaymentAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }
}
