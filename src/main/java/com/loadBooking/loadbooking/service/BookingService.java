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
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class BookingService {

    private final BookingRepository bookingRepository;
    private final LoadRepository loadRepository;
    private final LoadService loadService;

    public BookingDto createBooking(BookingDto bookingDto) {
        log.info("Creating a new booking for {}", bookingDto.getLoadId());

        Load load= loadRepository.findById(bookingDto.getLoadId()).orElseThrow(()->new ResourceNotFoundException("Load not found with Id:"+bookingDto.getLoadId()));
        if(load.getStatus()== LoadStatus.CANCELLED){
            throw  new ValidationException("Cannot create booking for cancelled load");
        }
        Booking booking = mapToEntity(bookingDto);
        booking.setRequestedAt(LocalDateTime.now());
        booking.setStatus(BookingStatus.PENDING);

        Booking savedBooking = bookingRepository.save(booking);
        loadService.updateLoadStatus(bookingDto.getLoadId(),LoadStatus.BOOKED);

        log.info("Booking created with ID: {}",savedBooking.getId());
        return mapToDto(savedBooking);
    }

    public PageResponse<BookingDto> getBookingsWithFilters(UUID loadId,String transporterId, BookingStatus status ,int page,int size){
        log.info("Fetching bookings with filters-LoadId: {},transporterId: {},status: {}",loadId,transporterId,status);
        Pageable pageable= PageRequest.of(page,size, Sort.by("requestedAt").descending());
        Page<Booking> bookingPage=bookingRepository.findBookingsWithFilters(loadId,transporterId,status,pageable);
        return mapToPageResponse(bookingPage);
    }

    public BookingDto getBookingById(UUID bookingId){
        log.info("Getting booking by ID: {}", bookingId);
        Booking booking= bookingRepository.findById(bookingId).orElseThrow(()->new ResourceNotFoundException("Booking not found with ID:"+bookingId));
        return mapToDto(booking);
    }

    public BookingDto updateBooking(UUID bookingId, BookingDto bookingDto) {
        log.info("Updating booking by ID: {}", bookingId);
        Booking existingBooking= bookingRepository.findById(bookingId).orElseThrow(()->new ResourceNotFoundException("Booking not found with ID:"+bookingId));

        validateStatusTransition(existingBooking.getStatus(),bookingDto.getStatus());
        updateBookingFields(existingBooking,bookingDto);
        Booking updatedBooking= bookingRepository.save(existingBooking);

        handleBookingStatusChange(updatedBooking);
        log.info("Booking updated with ID: {}",updatedBooking.getId());
        return mapToDto(updatedBooking);
    }

    public void deleteBooking(UUID bookingId){
        log.info("Deleting booking by ID: {}", bookingId);
        Booking booking=bookingRepository.findById(bookingId).orElseThrow(()->new ResourceNotFoundException("Booking not found with ID:"+bookingId));
        UUID loadId=booking.getLoadId();
        bookingRepository.delete(booking);

        checkAndRevertLoadStatus(loadId);
        log.info("Booking Deleted with ID: {}",bookingId);
    }

    private void validateStatusTransition(BookingStatus currentStatus, BookingStatus newStatus){
        if(currentStatus==BookingStatus.ACCEPTED && newStatus!=BookingStatus.ACCEPTED){
            throw new InvalidStatusTransitionException("Cannot change status from ACCEPTED");
        }
        if(currentStatus==BookingStatus.REJECTED && newStatus==BookingStatus.ACCEPTED){
            throw new InvalidStatusTransitionException("Cannot change status from REJECTED");
        }
    }

    private void updateBookingFields(Booking existingBooking, BookingDto bookingDto) {
        existingBooking.setTransporterId(bookingDto.getTransporterId());
        existingBooking.setProposedRate(bookingDto.getProposedRate());
        existingBooking.setComment(bookingDto.getComment());
        if(bookingDto.getStatus()!=null){
            existingBooking.setStatus(bookingDto.getStatus());
        }
    }

    private void handleBookingStatusChange(Booking booking){
        if(booking.getStatus()==BookingStatus.REJECTED){
            checkAndRevertLoadStatus(booking.getLoadId());
        }
    }

    private void checkAndRevertLoadStatus(UUID loadId){
        List<Booking> activeBookings=bookingRepository.findByLoadId(loadId);
        boolean hasActiveBookings = activeBookings.stream().anyMatch(b->b.getStatus()==BookingStatus.PENDING || b.getStatus()==BookingStatus.ACCEPTED);
        if(!hasActiveBookings){
            log.info("No active bookings found for loadId: {}, reverting status to POSTED",loadId);
            loadService.updateLoadStatus(loadId,LoadStatus.POSTED);
        }
    }

    private PageResponse<BookingDto> mapToPageResponse(Page<Booking> bookingPage){
        PageResponse<BookingDto> response = new PageResponse<>();
        response.setContent(bookingPage.getContent().stream().map(this::mapToDto).toList());
        response.setPageNumber(bookingPage.getNumber());
        response.setPageSize(bookingPage.getSize());
        response.setTotalPages(bookingPage.getTotalPages());
        response.setTotalElements(bookingPage.getTotalElements());
        response.setFirst(bookingPage.isFirst());
        response.setLast(bookingPage.isLast());
        response.setEmpty(bookingPage.isEmpty());
        return response;
    }


    private Booking mapToEntity(BookingDto bookingDto){
        Booking booking = new Booking();
        booking.setLoadId(bookingDto.getLoadId());
        booking.setTransporterId(bookingDto.getTransporterId());
        booking.setProposedRate(bookingDto.getProposedRate());
        booking.setComment(bookingDto.getComment());
        return booking;
    }

    private BookingDto mapToDto(Booking booking){
        BookingDto bookingDto = new BookingDto();
        bookingDto.setId(booking.getId());
        bookingDto.setLoadId(booking.getLoadId());
        bookingDto.setTransporterId(booking.getTransporterId());
        bookingDto.setProposedRate(booking.getProposedRate());
        bookingDto.setComment(booking.getComment());
        bookingDto.setStatus(booking.getStatus());
        bookingDto.setRequestedAt(booking.getRequestedAt());
        bookingDto.setCreatedAt(booking.getCreatedAt());
        bookingDto.setUpdatedAt(booking.getUpdatedAt());
        return bookingDto;
    }
}
