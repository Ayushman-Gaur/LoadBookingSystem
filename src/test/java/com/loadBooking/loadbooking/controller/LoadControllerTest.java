package com.loadBooking.loadbooking.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.loadBooking.loadbooking.DTOs.FacilityDto;
import com.loadBooking.loadbooking.DTOs.LoadDto;
import com.loadBooking.loadbooking.DTOs.PageResponse;
import com.loadBooking.loadbooking.enums.LoadStatus;
import com.loadBooking.loadbooking.exception.ResourceNotFoundException;
import com.loadBooking.loadbooking.service.LoadService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(LoadController.class)
public class LoadControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LoadService loadService;

    @Autowired
    private ObjectMapper objectMapper;

    private LoadDto testLoadDto;
    private UUID testLoadId;

    @BeforeEach
    void setUp() {
        testLoadId = UUID.randomUUID();

        FacilityDto facilityDto = new FacilityDto();
        facilityDto.setLoadingPoint("Mumbai");
        facilityDto.setUnloadingPoint("Delhi");
        facilityDto.setLoadingDate(LocalDateTime.now().plusDays(1));
        facilityDto.setUnloadingDate(LocalDateTime.now().plusDays(2));

        testLoadDto = new LoadDto();
        testLoadDto.setId(testLoadId);
        testLoadDto.setShipperId("SHIPPER001");
        testLoadDto.setFacility(facilityDto);
        testLoadDto.setProductType("Electronics");
        testLoadDto.setTruckType("Container");
        testLoadDto.setNoOfTrucks(2);
        testLoadDto.setWeight(1000.0);
        testLoadDto.setComment("Test load");
        testLoadDto.setStatus(LoadStatus.POSTED);
        testLoadDto.setDatePosted(LocalDateTime.now());
    }

    @Test
    void createLoad_ValidInput_ReturnsCreated() throws Exception {
        // Given
        when(loadService.createLoad(any(LoadDto.class))).thenReturn(testLoadDto);

        // When & Then
        mockMvc.perform(post("/load")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testLoadDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(testLoadId.toString()))
                .andExpect(jsonPath("$.shipperId").value("SHIPPER001"))
                .andExpect(jsonPath("$.status").value("POSTED"));
    }

    @Test
    void createLoad_InvalidInput_ReturnsBadRequest() throws Exception {
        // Given
        testLoadDto.setShipperId(""); // Invalid input

        // When & Then
        mockMvc.perform(post("/load")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testLoadDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getLoadById_ExistingLoad_ReturnsOk() throws Exception {
        // Given
        when(loadService.getLoadById(testLoadId)).thenReturn(testLoadDto);

        // When & Then
        mockMvc.perform(get("/load/{loadId}", testLoadId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testLoadId.toString()))
                .andExpect(jsonPath("$.shipperId").value("SHIPPER001"));
    }

    @Test
    void getLoadById_NonExistingLoad_ReturnsNotFound() throws Exception {
        // Given
        when(loadService.getLoadById(testLoadId)).thenThrow(new ResourceNotFoundException("Load not found"));

        // When & Then
        mockMvc.perform(get("/load/{loadId}", testLoadId))
                .andExpect(status().isNotFound());
    }

    @Test
    void getLoads_WithFilters_ReturnsOk() throws Exception {
        // Given
        PageResponse<LoadDto> pageResponse = new PageResponse<>();
        pageResponse.setContent(List.of(testLoadDto));
        pageResponse.setTotalElements(1L);
        pageResponse.setTotalPages(1);
        pageResponse.setPageNumber(0);
        pageResponse.setPageSize(10);

        when(loadService.getLoadsWithFilter(any(), any(), any(), eq(0), eq(10)))
                .thenReturn(pageResponse);

        // When & Then
        mockMvc.perform(get("/load")
                        .param("shipperId", "SHIPPER001")
                        .param("status", "POSTED")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].id").value(testLoadId.toString()));
    }

    @Test
    void updateLoad_ValidInput_ReturnsOk() throws Exception {
        // Given
        testLoadDto.setComment("Updated comment");
        when(loadService.updateLoad(eq(testLoadId), any(LoadDto.class))).thenReturn(testLoadDto);

        // When & Then
        mockMvc.perform(put("/load/{loadId}", testLoadId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testLoadDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testLoadId.toString()));
    }

    @Test
    void deleteLoad_ExistingLoad_ReturnsNoContent() throws Exception {
        // When & Then
        mockMvc.perform((RequestBuilder) delete("/load/{loadId}", testLoadId))
                .andExpect(status().isNoContent());
    }
}
