package com.loadBooking.loadbooking.repository;

import com.loadBooking.loadbooking.entity.Load;
import com.loadBooking.loadbooking.enums.LoadStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface LoadRepository extends JpaRepository<Load, UUID> {
    @Query("SELECT l FROM Load l WHERE"+"" +
            "(:shipperId IS NULL OR l.shipperId= :shipperId) AND"+
            "(:truckType IS NULL OR l.truckType=:truckType) AND"+
            "(:status IS NULL OR l.status=:status)")
    Page<Load> findByLoadsWithFilters(
            @Param("shipperId") String shipperId,
            @Param("truckType") String truckType,
            @Param("status") LoadStatus status,
            Pageable pageable
    );
}
