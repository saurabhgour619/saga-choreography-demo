package com.moviebooking.seat.mapper;

import com.moviebooking.seat.dto.SeatResponse;
import com.moviebooking.seat.entity.Seat;
import org.springframework.stereotype.Component;

/**
 * Mapper for converting between Seat entity and DTOs.
 */
@Component
public class SeatMapper {

    /**
     * Convert Seat entity to SeatResponse DTO.
     */
    public SeatResponse toResponse(Seat seat) {
        return SeatResponse.builder()
                .id(seat.getId())
                .movieId(seat.getMovieId())
                .seatNumber(seat.getSeatNumber())
                .status(seat.getStatus())
                .bookingId(seat.getBookingId())
                .createdAt(seat.getCreatedAt())
                .updatedAt(seat.getUpdatedAt())
                .build();
    }
}
