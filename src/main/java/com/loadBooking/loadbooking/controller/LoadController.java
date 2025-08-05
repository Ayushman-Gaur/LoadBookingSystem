package com.loadBooking.loadbooking.controller;

import com.loadBooking.loadbooking.DTOs.LoadDto;
import com.loadBooking.loadbooking.DTOs.PageResponse;
import com.loadBooking.loadbooking.enums.LoadStatus;
import com.loadBooking.loadbooking.service.LoadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.xml.bind.ValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/load")
@RequiredArgsConstructor
@Slf4j
@Tag(name="Load Management",description = "APIs for managing loads")
public class LoadController {

    private final LoadService loadService;
    @Operation(summary = "Create a new load",description = "Creates a new load with the provided details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201",description = "Load created successfully"),
            @ApiResponse(responseCode = "400",description = "Invalid input data"),
            @ApiResponse(responseCode = "500",description = "Internal server error")
    })
    @PostMapping("/create")
    public ResponseEntity<LoadDto> createLoad(@Valid @RequestBody LoadDto loadDto) throws ValidationException {
        log.info("Received request to create a new load for shipper: {}",loadDto.getShipperId());
        LoadDto createdLoad=loadService.createLoad(loadDto);
        return new ResponseEntity<>(createdLoad, HttpStatus.CREATED);
    }

    @Operation(summary = "Get loads with filter",description = "Retrieves load with optional filtering and pagination")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",description = "Load retrieved successfully"),
            @ApiResponse(responseCode = "400",description = "Invalid parameters"),
            @ApiResponse(responseCode = "500",description = "Internal server error")
    })
    @GetMapping
    public ResponseEntity<PageResponse<LoadDto>>getLoads(
            @Parameter(description = "Filter by shipper ID") @RequestParam(required = false) String shipperId,
            @Parameter(description = "Filter by truck type") @RequestParam(required = false) String truckType,
            @Parameter(description = "Filter by load status") @RequestParam(required = false) LoadStatus status,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size
    ){
        log.info("Received request to get loads with filters");
        PageResponse<LoadDto> loads=loadService.getLoadsWithFilter(shipperId,truckType,status,page,size);
        return ResponseEntity.ok(loads);
    }

    @Operation(summary = "Get load by ID", description = "Retrieves a specific load by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Load found"),
            @ApiResponse(responseCode = "404", description = "Load not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/{loadId}")
    public ResponseEntity<LoadDto>getLoadById(
            @Parameter(description = "Load ID" ) @PathVariable UUID loadId
    ){
        log.info("Received request to get load by ID");
        LoadDto load=loadService.getLoadById(loadId);
        return ResponseEntity.ok(load);
    }
    @Operation(summary = "Delete load", description = "Deletes a load by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Load deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Load not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping("/{loadId}")
    public ResponseEntity<Void> deleteLoad(@Parameter(description = "Load ID") @PathVariable UUID loadId){
        log.info("Received request to delete load by ID");
        loadService.deleteLoad(loadId);
        return ResponseEntity.noContent().build();
    }
}
