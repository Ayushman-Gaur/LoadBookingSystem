package com.loadBooking.loadbooking.service;

import com.loadBooking.loadbooking.DTOs.FacilityDto;
import com.loadBooking.loadbooking.DTOs.LoadDto;
import com.loadBooking.loadbooking.DTOs.PageResponse;
import com.loadBooking.loadbooking.entity.Load;
import com.loadBooking.loadbooking.enums.LoadStatus;
import com.loadBooking.loadbooking.exception.ResourceNotFoundException;
import com.loadBooking.loadbooking.repository.BookingRepository;
import com.loadBooking.loadbooking.repository.LoadRepository;
import jakarta.xml.bind.ValidationException;
import org.springframework.data.domain.Page;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoadServiceTest {
    @Mock
    private LoadRepository loadRepository;
    @Mock
    private BookingRepository bookingRepository;
    @InjectMocks
    private LoadService loadService;
    private LoadDto testloadDto;
    private Load testLoad;
    private UUID testLoadId;

    @BeforeEach
    void setUp(){
        testLoadId=UUID.randomUUID();

        FacilityDto facilityDto=new FacilityDto();
        facilityDto.setLoadingPoint("Mumbai");
        facilityDto.setUnloadingPoint("Delhi");
        facilityDto.setLoadingDate(LocalDateTime.now().plusDays(1));
        facilityDto.setUnloadingDate(LocalDateTime.now().plusDays(2));

        testloadDto =new LoadDto();
        testloadDto.setShipperId("SHIPPER001");
        testloadDto.setFacility(facilityDto);
        testloadDto.setProductType("Electronics");
        testloadDto.setTruckType("Container");
        testloadDto.setNoOfTrucks(2);
        testloadDto.setWeight(1000.0);
        testloadDto.setComment("This is a test load");

        testLoad=new Load();
        testLoad.setId(testLoadId);
        testLoad.setShipperId("SHIPPER001");
        testLoad.setStatus(LoadStatus.POSTED);
        testLoad.setDatePosted(LocalDateTime.now());
    }

    @Test
    void createLoad_ValidInput_ReturnsCreatedLoad() throws ValidationException {

        //Given
        when(loadRepository.save(any(Load.class))).thenReturn(testLoad);

        //when
        LoadDto result= loadService.createLoad(testloadDto);

        //then
        assertNotNull(result);
        assertEquals(testLoadId,result.getId());
        assertEquals(LoadStatus.POSTED,result.getStatus());
        assertEquals("SHIPPER001",result.getShipperId());
        verify(loadRepository,times(1)).save(any(Load.class));
    }

    @Test
    void createLoad_InvalidDates_ThrowsValidationException() {
        // Given
        testloadDto.getFacility().setUnloadingDate(LocalDateTime.now().minusDays(1));

        // When & Then
        assertThrows(ValidationException.class, () -> loadService.createLoad(testloadDto));
        verify(loadRepository, never()).save(any(Load.class));
    }

    @Test
    void getLoadById_ExistingLoad_ReturnsLoad() {
        // Given
        when(loadRepository.findById(testLoadId)).thenReturn(Optional.of(testLoad));

        // When
        LoadDto result = loadService.getLoadById(testLoadId);

        // Then
        assertNotNull(result);
        assertEquals(testLoadId, result.getId());
        assertEquals("SHIPPER001", result.getShipperId());
    }

    @Test
    void getLoadById_NonExistingLoad_ThrowsResourceNotFoundException() {
        // Given
        when(loadRepository.findById(testLoadId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> loadService.getLoadById(testLoadId));
    }

    @Test
    void getLoadsWithFilters_ValidParameters_ReturnsPageResponse() {
        // Given
        Page<Load> mockPage = new PageImpl<>(List.of(testLoad));
        when(loadRepository.findByLoadsWithFilters(any(), any(), any(), any(Pageable.class)))
                .thenReturn(mockPage);

        // When
        PageResponse<LoadDto> result = loadService.getLoadsWithFilter("SHIPPER001", "Container", LoadStatus.POSTED, 0, 10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(testLoadId, result.getContent().get(0).getId());
    }

    @Test
    void updateLoad_ValidInput_ReturnsUpdatedLoad() throws ValidationException {
        // Given
        when(loadRepository.findById(testLoadId)).thenReturn(Optional.of(testLoad));
        when(loadRepository.save(any(Load.class))).thenReturn(testLoad);

        testloadDto.setComment("Updated comment");

        // When
        LoadDto result = loadService.updateLoad(testLoadId, testloadDto);

        // Then
        assertNotNull(result);
        assertEquals(testLoadId, result.getId());
        verify(loadRepository, times(1)).save(any(Load.class));
    }

    @Test
    void updateLoad_CancelledLoad_ThrowsValidationException() {
        // Given
        testLoad.setStatus(LoadStatus.CANCELLED);
        when(loadRepository.findById(testLoadId)).thenReturn(Optional.of(testLoad));

        // When & Then
        assertThrows(ValidationException.class, () -> loadService.updateLoad(testLoadId, testloadDto));
        verify(loadRepository, never()).save(any(Load.class));
    }

    @Test
    void deleteLoad_ExistingLoad_DeletesSuccessfully() {
        // Given
        when(loadRepository.findById(testLoadId)).thenReturn(Optional.of(testLoad));

        // When
        loadService.deleteLoad(testLoadId);

        // Then
        verify(loadRepository, times(1)).delete(testLoad);
    }

    @Test
    void updateLoadStatus_ValidInput_UpdatesStatus() {
        // Given
        when(loadRepository.findById(testLoadId)).thenReturn(Optional.of(testLoad));
        when(loadRepository.save(any(Load.class))).thenReturn(testLoad);

        // When
        loadService.updateLoadStatus(testLoadId, LoadStatus.BOOKED);

        // Then
        verify(loadRepository, times(1)).save(any(Load.class));
    }

}
