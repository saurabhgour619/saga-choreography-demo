package com.moviebooking.booking.mapper;

import com.moviebooking.booking.dto.BookingRequest;
import com.moviebooking.booking.dto.BookingResponse;
import com.moviebooking.booking.entity.Booking;
import com.moviebooking.booking.enums.BookingStatus;
import org.springframework.stereotype.Component;

/**
 * Mapper for converting between Booking entity and DTOs.
 * Implements the Mapper pattern for clean separation of concerns.
 */
@Component
public class BookingMapper {

    /**
     * Convert BookingRequest DTO to Booking entity.
     */
    public Booking toEntity(BookingRequest request) {
        return Booking.builder()
                .movieId(request.getMovieId())
                .seatNumbers(request.getSeatNumbers())
                .amount(request.getAmount())
                .status(BookingStatus.PENDING)
                .build();
    }

    /**
     * Convert Booking entity to BookingResponse DTO.
     */
    public BookingResponse toResponse(Booking booking) {
        return BookingResponse.builder()
                .id(booking.getId())
                .movieId(booking.getMovieId())
                .seatNumbers(booking.getSeatNumbers())
                .amount(booking.getAmount())
                .status(booking.getStatus())
                .createdAt(booking.getCreatedAt())
                .updatedAt(booking.getUpdatedAt())
                .build();
    }
}
