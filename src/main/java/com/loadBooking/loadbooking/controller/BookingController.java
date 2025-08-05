package com.loadBooking.loadbooking.controller;

import com.loadBooking.loadbooking.DTOs.BookingDto;
import com.loadBooking.loadbooking.DTOs.PageResponse;
import com.loadBooking.loadbooking.enums.BookingStatus;
import com.loadBooking.loadbooking.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/booking")
@Tag(name="Booking Management",description = "APIs For managing Bookings")
public class BookingController {

    private final BookingService bookingService;

    @Operation(summary = "Create a new booking", description = "Creates a new booking for a load")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Booking created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data or load is cancelled"),
            @ApiResponse(responseCode = "404", description = "Load not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/create")
    public ResponseEntity<BookingDto> createBooking(@Valid @RequestBody BookingDto bookingDto){
        log.info("Received request to create booking for a load: {}",bookingDto.getLoadId());
        BookingDto bookedDto=bookingService.createBooking(bookingDto);
        return new ResponseEntity<>(bookedDto, HttpStatus.CREATED);
    }

    @Operation(summary = "Get bookings with filters", description = "Retrieves bookings with optional filtering and pagination")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Bookings retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid parameters"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping
    public ResponseEntity<PageResponse<BookingDto>> getBookings(
            @Parameter(description = "Filter by load ID") @RequestParam(required = false) UUID loadId,
            @Parameter(description = "Filter by transporter ID") @RequestParam(required = false) String transporterId,
            @Parameter(description = "Filter by booking status") @RequestParam(required = false) BookingStatus status,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size
    )
    {
        log.info("Received request to get all bookings for a load: {}",loadId);
        PageResponse<BookingDto> bookings=bookingService.getBookingsWithFilters(loadId,transporterId,status,page,size);
        return ResponseEntity.ok(bookings);
    }

    @Operation(summary = "Get booking by ID", description = "Retrieves a specific booking by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Booking found"),
            @ApiResponse(responseCode = "404", description = "Booking not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/{bookingId}")
    public ResponseEntity<BookingDto>getBookingById(@Parameter(description = "Booking ID") @PathVariable UUID bookingId){
        log.info("Received request to get booking by ID: {}",bookingId);
        BookingDto bookingDto=bookingService.getBookingById(bookingId);
        return ResponseEntity.ok(bookingDto);
    }

    @Operation(summary = "Update booking", description = "Updates an existing booking")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Booking updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data or status transition"),
            @ApiResponse(responseCode = "404", description = "Booking not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping("/{bookingId}")
    public ResponseEntity<BookingDto> updateBooking(
            @Parameter(description = "Booking Id") @PathVariable UUID bookingId,
            @Valid @RequestBody BookingDto bookingDto
    ){
        log.info("Received request to update booking for a load: {}",bookingId);
        BookingDto updatedBooking=bookingService.updateBooking(bookingId,bookingDto);
        return ResponseEntity.ok(updatedBooking);
    }

    @Operation(summary = "Delete booking", description = "Deletes a booking by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Booking deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Booking not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping("/{bookingId}")
    public ResponseEntity<Void> deleteBooking(@Parameter(description = "Booking ID") @PathVariable UUID bookingId){
        log.info("Received request to delete booking for a load: {}",bookingId);
        bookingService.deleteBooking(bookingId);
        return ResponseEntity.noContent().build();
    }
}
