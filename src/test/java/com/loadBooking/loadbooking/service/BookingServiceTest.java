package com.loadBooking.loadbooking.service;

import com.loadBooking.loadbooking.DTOs.BookingDto;
import com.loadBooking.loadbooking.DTOs.PageResponse;
import com.loadBooking.loadbooking.entity.Booking;
import com.loadBooking.loadbooking.entity.Load;
import com.loadBooking.loadbooking.enums.BookingStatus;
import com.loadBooking.loadbooking.enums.LoadStatus;
import com.loadBooking.loadbooking.exception.InvalidStatusTransitionException;
import com.loadBooking.loadbooking.exception.ResourceNotFoundException;
import com.loadBooking.loadbooking.exception.ValidationException;
import com.loadBooking.loadbooking.repository.BookingRepository;
import com.loadBooking.loadbooking.repository.LoadRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {
    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private LoadRepository loadRepository;

    @Mock
    private LoadService loadService;

    @InjectMocks
    private BookingService bookingService;

    private BookingDto testBookingDto;
    private Booking testBooking;
    private Load testLoad;
    private UUID testBookingId;
    private UUID testLoadId;

    @BeforeEach
    void setUp() {
        testBookingId = UUID.randomUUID();
        testLoadId = UUID.randomUUID();

        testBookingDto = new BookingDto();
        testBookingDto.setLoadId(testLoadId);
        testBookingDto.setTransporterId("TRANS001");
        testBookingDto.setProposedRate(50000.0);
        testBookingDto.setComment("Test booking");

        testBooking = new Booking();
        testBooking.setId(testBookingId);
        testBooking.setLoadId(testLoadId);
        testBooking.setTransporterId("TRANS001");
        testBooking.setProposedRate(50000.0);
        testBooking.setStatus(BookingStatus.PENDING);
        testBooking.setRequestedAt(LocalDateTime.now());

        testLoad = new Load();
        testLoad.setId(testLoadId);
        testLoad.setStatus(LoadStatus.POSTED);
    }

    @Test
    void createBooking_ValidInput_ReturnsCreatedBooking() {
        // Given
        when(loadRepository.findById(testLoadId)).thenReturn(Optional.of(testLoad));
        when(bookingRepository.save(any(Booking.class))).thenReturn(testBooking);

        // When
        BookingDto result = bookingService.createBooking(testBookingDto);

        // Then
        assertNotNull(result);
        assertEquals(testBookingId, result.getId());
        assertEquals(testLoadId, result.getLoadId());
        assertEquals("TRANS001", result.getTransporterId());
        assertEquals(BookingStatus.PENDING, result.getStatus());
        verify(bookingRepository, times(1)).save(any(Booking.class));
        verify(loadService, times(1)).updateLoadStatus(testLoadId, LoadStatus.BOOKED);
    }

    @Test
    void createBooking_CancelledLoad_ThrowsValidationException() {
        // Given
        testLoad.setStatus(LoadStatus.CANCELLED);
        when(loadRepository.findById(testLoadId)).thenReturn(Optional.of(testLoad));

        // When & Then
        assertThrows(ValidationException.class, () -> bookingService.createBooking(testBookingDto));
        verify(bookingRepository, never()).save(any(Booking.class));
        verify(loadService, never()).updateLoadStatus(any(), any());
    }

    @Test
    void createBooking_NonExistingLoad_ThrowsResourceNotFoundException() {
        // Given
        when(loadRepository.findById(testLoadId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> bookingService.createBooking(testBookingDto));
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void getBookingById_ExistingBooking_ReturnsBooking() {
        // Given
        when(bookingRepository.findById(testBookingId)).thenReturn(Optional.of(testBooking));

        // When
        BookingDto result = bookingService.getBookingById(testBookingId);

        // Then
        assertNotNull(result);
        assertEquals(testBookingId, result.getId());
        assertEquals(testLoadId, result.getLoadId());
        assertEquals("TRANS001", result.getTransporterId());
    }

    @Test
    void getBookingById_NonExistingBooking_ThrowsResourceNotFoundException() {
        // Given
        when(bookingRepository.findById(testBookingId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> bookingService.getBookingById(testBookingId));
    }

    @Test
    void getBookingsWithFilters_ValidParameters_ReturnsPageResponse() {
        // Given
        Page<Booking> mockPage = new PageImpl<>(List.of(testBooking));
        when(bookingRepository.findBookingsWithFilters(any(), any(), any(), any(Pageable.class)))
                .thenReturn(mockPage);

        // When
        PageResponse<BookingDto> result = bookingService.getBookingsWithFilters(testLoadId, "TRANS001", BookingStatus.PENDING, 0, 10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(testBookingId, result.getContent().get(0).getId());
    }

    @Test
    void updateBooking_ValidInput_ReturnsUpdatedBooking() {
        // Given
        when(bookingRepository.findById(testBookingId)).thenReturn(Optional.of(testBooking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(testBooking);

        testBookingDto.setStatus(BookingStatus.ACCEPTED);
        testBookingDto.setComment("Updated comment");

        // When
        BookingDto result = bookingService.updateBooking(testBookingId, testBookingDto);

        // Then
        assertNotNull(result);
        assertEquals(testBookingId, result.getId());
        verify(bookingRepository, times(1)).save(any(Booking.class));
    }

    @Test
    void updateBooking_InvalidStatusTransition_ThrowsInvalidStatusTransitionException() {
        // Given
        testBooking.setStatus(BookingStatus.ACCEPTED);
        when(bookingRepository.findById(testBookingId)).thenReturn(Optional.of(testBooking));

        testBookingDto.setStatus(BookingStatus.REJECTED);

        // When & Then
        assertThrows(InvalidStatusTransitionException.class, () -> bookingService.updateBooking(testBookingId, testBookingDto));
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void deleteBooking_ExistingBooking_DeletesSuccessfully() {
        // Given
        when(bookingRepository.findById(testBookingId)).thenReturn(Optional.of(testBooking));
        when(bookingRepository.findByLoadId(testLoadId)).thenReturn(List.of());

        // When
        bookingService.deleteBooking(testBookingId);

        // Then
        verify(bookingRepository, times(1)).delete(testBooking);
        verify(loadService, times(1)).updateLoadStatus(testLoadId, LoadStatus.POSTED);
    }
}
