package com.loadBooking.loadbooking.entity;

import com.loadBooking.loadbooking.enums.BookingStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @NotNull(message = "Load Id is required")
    @Column(name = "load_id",nullable = false)
    private UUID loadId;

    private String transporterId;

    private Double proposedRate;

    private String comment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status=BookingStatus.PENDING;

    private LocalDateTime requestedAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public void prePersist(){
        if(requestedAt == null){
            requestedAt = LocalDateTime.now();
        }
        if(status==null){
            status = BookingStatus.PENDING;
        }
    }


}
