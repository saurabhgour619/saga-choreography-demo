package com.moviebooking.payment.repository;

import com.moviebooking.payment.entity.Payment;
import com.moviebooking.payment.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Payment entity.
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    /**
     * Find payment by booking ID.
     */
    Optional<Payment> findByBookingId(Long bookingId);

    /**
     * Find all payments by status.
     */
    List<Payment> findByStatus(PaymentStatus status);

    /**
     * Check if payment exists for booking.
     */
    boolean existsByBookingId(Long bookingId);
}
