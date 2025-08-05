package com.loadBooking.loadbooking.entity;

import com.loadBooking.loadbooking.enums.LoadStatus;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "loads")
public class Load {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;
    @NotBlank(message = "Shipper Id is required")
    @Column(name = "shipper_id",nullable = false)
    private String shipperId;

    @Valid
    @Embedded
    private Facility facility;

    @NotBlank(message = "Product type is required")
    @Column(name = "product_type",nullable = false)
    private String productType;

    @NotBlank(message = "Truck type is required")
    @Column(name = "truck_type",nullable = false)
    private String truckType;

    @Positive(message = "Number of trucks must be Positive")
    @Column(name = "no_of_trucks",nullable = false)
    private Integer noOfTrucks;

    @Positive(message = "weight must be Positive")
    @Column(nullable = false)
    private Double weight;

    @Column(columnDefinition = "Text")
    private String comment;

    @Column(name = "date_posted")
    private LocalDateTime datePosted;

    @Enumerated(EnumType.STRING)
//    @Column(nullable = false)
    private LoadStatus status=LoadStatus.POSTED;

    @CreationTimestamp
    @Column(name = "created_at",updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist(){
        if(datePosted==null){
            datePosted=LocalDateTime.now();
        }
        if(status==null){
            status=LoadStatus.POSTED;
        }
    }

}
