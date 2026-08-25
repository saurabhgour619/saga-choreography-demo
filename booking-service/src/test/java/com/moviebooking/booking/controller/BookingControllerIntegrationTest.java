package com.moviebooking.booking.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.moviebooking.booking.dto.BookingRequest;
import com.moviebooking.booking.dto.BookingResponse;
import com.moviebooking.booking.enums.BookingStatus;
import com.moviebooking.booking.service.BookingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for BookingController.
 * Tests REST API endpoints.
 */
@WebMvcTest(BookingController.class)
@DisplayName("Booking Controller Integration Tests")
class BookingControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BookingService bookingService;

    private BookingRequest bookingRequest;
    private BookingResponse bookingResponse;

    @BeforeEach
    void setUp() {
        bookingRequest = BookingRequest.builder()
                .movieId("MOV001")
                .seatNumbers(Arrays.asList("A1", "A2"))
                .amount(new BigDecimal("25.00"))
                .build();

        bookingResponse = BookingResponse.builder()
                .id(1L)
                .movieId("MOV001")
                .seatNumbers(Arrays.asList("A1", "A2"))
                .amount(new BigDecimal("25.00"))
                .status(BookingStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Should create booking successfully")
    void shouldCreateBookingSuccessfully() throws Exception {
        // Given
        when(bookingService.createBooking(any(BookingRequest.class)))
                .thenReturn(bookingResponse);

        // When & Then
        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookingRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.movieId").value("MOV001"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    @DisplayName("Should return validation error for invalid request")
    void shouldReturnValidationErrorForInvalidRequest() throws Exception {
        // Given - invalid request with empty movieId
        BookingRequest invalidRequest = BookingRequest.builder()
                .movieId("")
                .seatNumbers(Arrays.asList("A1"))
                .amount(new BigDecimal("25.00"))
                .build();

        // When & Then
        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should get booking by ID")
    void shouldGetBookingById() throws Exception {
        // Given
        when(bookingService.getBookingById(1L)).thenReturn(bookingResponse);

        // When & Then
        mockMvc.perform(get("/api/bookings/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.movieId").value("MOV001"));
    }

    @Test
    @DisplayName("Should get all bookings")
    void shouldGetAllBookings() throws Exception {
        // Given
        List<BookingResponse> bookings = Arrays.asList(bookingResponse);
        when(bookingService.getAllBookings()).thenReturn(bookings);

        // When & Then
        mockMvc.perform(get("/api/bookings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].movieId").value("MOV001"));
    }
}
