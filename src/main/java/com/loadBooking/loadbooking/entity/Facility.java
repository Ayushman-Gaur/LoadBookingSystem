package com.loadBooking.loadbooking.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
@Builder
public class Facility {
    @NotBlank(message = "Loading point is required")
    @Column(name = "loading_point",nullable = false)
    private String loadingPoint;

    @NotBlank(message = "unLoading point is required")
    @Column(name = "unloading_point",nullable = false)
    private String unloadingPoint;

    @NotNull(message = "Loading date is required")
    @Column(name = "loading_date",nullable = false)
    private LocalDateTime loadingDate;

    @NotNull(message = "unLoading date is required")
    @Column(name = "unloading_date",nullable = false)
    private LocalDateTime unloadingDate;
}
