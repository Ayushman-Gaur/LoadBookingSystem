package com.loadBooking.loadbooking.DTOs;

import com.loadBooking.loadbooking.enums.LoadStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoadDto {

    private UUID id;

    private String shipperId;

    private FacilityDto facility;

    private String productType;

    private String truckType;

    private Integer noOfTrucks;

    private Double weight;

    private String comment;
    private LocalDateTime datePosted;
    private LoadStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
