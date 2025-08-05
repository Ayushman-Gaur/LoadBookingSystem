package com.loadBooking.loadbooking.DTOs;

import com.loadBooking.loadbooking.enums.BookingStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookingDto {

    private UUID id;
    @NotNull(message = "Load Id is required")
    private UUID loadId;
    @NotBlank(message = "Transporter Id is required")
    private String transporterId;
    @Positive(message = "Proposed rate must be Positive")
    private Double proposedRate;

    private String comment;
    private BookingStatus status;
    private LocalDateTime requestedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
