package com.loadBooking.loadbooking.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.loadBooking.loadbooking.DTOs.BookingDto;
import com.loadBooking.loadbooking.DTOs.PageResponse;
import com.loadBooking.loadbooking.enums.BookingStatus;
import com.loadBooking.loadbooking.exception.ResourceNotFoundException;
import com.loadBooking.loadbooking.service.BookingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookingController.class)
class BookingControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockBean
    private BookingService bookingService;
    @Autowired
    private ObjectMapper objectMapper;

    private BookingDto testBookingDto;
    private UUID testBookingId;
    private UUID testLoadId;

    @BeforeEach
    void setUp() {
        testBookingId = UUID.randomUUID();
        testLoadId = UUID.randomUUID();

        testBookingDto = new BookingDto();
        testBookingDto.setId(testBookingId);
        testBookingDto.setLoadId(testLoadId);
        testBookingDto.setTransporterId("TRANS001");
        testBookingDto.setProposedRate(50000.0);
        testBookingDto.setComment("Test booking");
        testBookingDto.setStatus(BookingStatus.PENDING);
        testBookingDto.setRequestedAt(LocalDateTime.now());
    }

    @Test
    void createBooking_ValidInput_ReturnsCreated() throws Exception {
        // Given
        when(bookingService.createBooking(any(BookingDto.class))).thenReturn(testBookingDto);

        // When & Then
        mockMvc.perform(post("/booking")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testBookingDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(testBookingId.toString()))
                .andExpect(jsonPath("$.loadId").value(testLoadId.toString()))
                .andExpect(jsonPath("$.transporterId").value("TRANS001"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void createBooking_InvalidInput_ReturnsBadRequest() throws Exception {
        // Given
        testBookingDto.setTransporterId(""); // Invalid input

        // When & Then
        mockMvc.perform(post("/booking")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testBookingDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getBookingById_ExistingBooking_ReturnsOk() throws Exception {
        // Given
        when(bookingService.getBookingById(testBookingId)).thenReturn(testBookingDto);

        // When & Then
        mockMvc.perform(get("/booking/{bookingId}", testBookingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testBookingId.toString()))
                .andExpect(jsonPath("$.transporterId").value("TRANS001"));
    }

    @Test
    void getBookingById_NonExistingBooking_ReturnsNotFound() throws Exception {
        // Given
        when(bookingService.getBookingById(testBookingId)).thenThrow(new ResourceNotFoundException("Booking not found"));

        // When & Then
        mockMvc.perform(get("/booking/{bookingId}", testBookingId))
                .andExpect(status().isNotFound());
    }

    @Test
    void getBookings_WithFilters_ReturnsOk() throws Exception {
        // Given
        PageResponse<BookingDto> pageResponse = new PageResponse<>();
        pageResponse.setContent(List.of(testBookingDto));
        pageResponse.setTotalElements(1L);
        pageResponse.setTotalPages(1);
        pageResponse.setPageNumber(0);
        pageResponse.setPageSize(10);

        when(bookingService.getBookingsWithFilters(any(), any(), any(), eq(0), eq(10)))
                .thenReturn(pageResponse);

        // When & Then
        mockMvc.perform(get("/booking")
                        .param("loadId", testLoadId.toString())
                        .param("status", "PENDING")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].id").value(testBookingId.toString()));
    }

    @Test
    void updateBooking_ValidInput_ReturnsOk() throws Exception {
        // Given
        testBookingDto.setStatus(BookingStatus.ACCEPTED);
        when(bookingService.updateBooking(eq(testBookingId), any(BookingDto.class))).thenReturn(testBookingDto);

        // When & Then
        mockMvc.perform(put("/booking/{bookingId}", testBookingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testBookingDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testBookingId.toString()))
                .andExpect(jsonPath("$.status").value("ACCEPTED"));
    }

    @Test
    void deleteBooking_ExistingBooking_ReturnsNoContent() throws Exception {
        // When & Then
        mockMvc.perform(delete("/booking/{bookingId}", testBookingId))
                .andExpect(status().isNoContent());
    }
}
