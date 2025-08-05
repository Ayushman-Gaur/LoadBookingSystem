package com.loadBooking.loadbooking.DTOs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FacilityDto {

    @NotNull(message = "Loading point is required")
    private String loadingPoint;
    @NotNull(message = "unLoading point is required")
    private String unloadingPoint;
    @NotNull(message = "Loading date is required")
    private LocalDateTime loadingDate;
    @NotNull(message = "unLoading date is required")
    private LocalDateTime unloadingDate;
}
