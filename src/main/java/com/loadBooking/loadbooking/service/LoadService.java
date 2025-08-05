package com.loadBooking.loadbooking.service;

import com.loadBooking.loadbooking.DTOs.FacilityDto;
import com.loadBooking.loadbooking.DTOs.LoadDto;
import com.loadBooking.loadbooking.DTOs.PageResponse;
import com.loadBooking.loadbooking.entity.Facility;
import com.loadBooking.loadbooking.entity.Load;
import com.loadBooking.loadbooking.enums.LoadStatus;
import com.loadBooking.loadbooking.exception.ResourceNotFoundException;
import com.loadBooking.loadbooking.repository.BookingRepository;
import com.loadBooking.loadbooking.repository.LoadRepository;
import jakarta.xml.bind.ValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Pageable;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class LoadService {

    private final LoadRepository loadRepository;
    private final BookingRepository bookingRepository;

    public LoadDto createLoad(LoadDto loadDto) throws ValidationException {
        log.info("Creating new load for shipper: {}",loadDto.getShipperId());

        validateLoadDates(loadDto.getFacility());

        Load load = mapToEntity(loadDto);
        load.setDatePosted(LocalDateTime.now());
        load.setStatus(LoadStatus.POSTED);

        Load saveLoad=loadRepository.save(load);
        log.info("Load created with ID: {}",saveLoad.getId());
        return mapToDto(saveLoad);
    }
    @Transactional(readOnly = true)
    public PageResponse<LoadDto> getLoadsWithFilter(String shipperId, String truckType,LoadStatus status,int page,int size){
        log.info("Fetching loads with filters -shipperId: {},truckType: {},status: {}",shipperId,truckType,status);
        Pageable pageable= (Pageable) PageRequest.of(page,size, Sort.by("datePosted").descending());
        Page<Load> loadPage = loadRepository.findByLoadsWithFilters(shipperId,truckType,status, (org.springframework.data.domain.Pageable) pageable);
        return mapToPageResponse(loadPage);
    }

    @Transactional(readOnly = true)
    public LoadDto getLoadById(UUID loadId){
        log.info("Fetching load with ID: {}",loadId);
        Load load= loadRepository.findById(loadId).orElseThrow(()-> new ResourceNotFoundException("Load not found with ID: "+loadId));
        return mapToDto(load);
    }

    public LoadDto updateLoad(UUID loadId , LoadDto loadDto) throws ValidationException {
        log.info("Updating load with ID: {}",loadId);
        Load existingLoad= loadRepository.findById(loadId).orElseThrow(()-> new ResourceNotFoundException("Load not found with ID: "+loadId));
        if(existingLoad.getStatus()==LoadStatus.CANCELLED){
            throw new com.loadBooking.loadbooking.exception.ValidationException("Cannot update canceled load");
        }

        validateLoadDates(loadDto.getFacility());
        updateLoadFields(existingLoad,loadDto);

        Load updatedLoad=loadRepository.save(existingLoad);
        log.info("Load updated with ID: {}",updatedLoad.getId());
        return mapToDto(updatedLoad);
    }

    public void deleteLoad(UUID loadId){
        log.info("Deleting load with ID: {}",loadId);
        Load load=loadRepository.findById(loadId).orElseThrow(()-> new ResourceNotFoundException("Load not found with ID: "+loadId));
        loadRepository.delete(load);
        log.info("Load deleted with ID: {}",loadId);
    }

    public void updateLoadStatus(UUID loadId, LoadStatus status){
        log.info("Updating load status with ID: {}",loadId);
        Load load= loadRepository.findById(loadId).orElseThrow(()-> new ResourceNotFoundException("Load not found with ID: "+loadId));
        load.setStatus(status);
        loadRepository.save(load);
        log.info("updated status with ID: {}",loadId);
    }





    private void updateLoadFields(Load existingLoad,LoadDto loadDto) {
        existingLoad.setShipperId(loadDto.getShipperId());
        existingLoad.setTruckType(loadDto.getTruckType());
        existingLoad.setProductType(loadDto.getProductType());
        existingLoad.setNoOfTrucks(loadDto.getNoOfTrucks());
        existingLoad.setWeight(loadDto.getWeight());
        existingLoad.setComment(loadDto.getComment());

        if(loadDto.getFacility()!=null){
            if(existingLoad.getFacility()==null){
                existingLoad.setFacility(new Facility());
            }
            existingLoad.getFacility().setLoadingPoint(loadDto.getFacility().getLoadingPoint());
            existingLoad.getFacility().setLoadingDate(loadDto.getFacility().getLoadingDate());
            existingLoad.getFacility().setUnloadingPoint(loadDto.getFacility().getUnloadingPoint());
            existingLoad.getFacility().setUnloadingDate(loadDto.getFacility().getUnloadingDate());
        }
    }

    private PageResponse<LoadDto> mapToPageResponse(Page<Load> loadPage){
        PageResponse<LoadDto> pageResponse = new PageResponse<>();
        pageResponse.setContent(loadPage.getContent().stream().map(this::mapToDto).toList());
        pageResponse.setPageNumber(loadPage.getNumber());
        pageResponse.setPageSize(loadPage.getSize());
        pageResponse.setTotalElements(loadPage.getTotalElements());
        pageResponse.setTotalPages(loadPage.getTotalPages());
        pageResponse.setFirst(loadPage.isFirst());
        pageResponse.setLast(loadPage.isLast());
        pageResponse.setEmpty(loadPage.isEmpty());
        return pageResponse;
    }


    private void validateLoadDates(FacilityDto facilityDto) throws ValidationException {
        if(facilityDto.getLoadingDate().isAfter(facilityDto.getUnloadingDate())){
            throw new ValidationException("Loading date cannot be after unloading date");
        }
        if(facilityDto.getLoadingDate().isBefore(LocalDateTime.now())){
            throw new ValidationException("Loading date cannot be in Past");
        }
    }

    private Load mapToEntity(LoadDto loadDto) {
        Load load = new Load();
        load.setShipperId(loadDto.getShipperId());
        load.setProductType(loadDto.getProductType());
        load.setTruckType(loadDto.getTruckType());
        load.setNoOfTrucks(loadDto.getNoOfTrucks());
        load.setWeight(loadDto.getWeight());
        load.setComment(loadDto.getComment());

        if(loadDto.getFacility()!=null){
            Facility facility = new Facility();
            facility.setLoadingPoint(loadDto.getFacility().getLoadingPoint());
            facility.setUnloadingPoint(loadDto.getFacility().getUnloadingPoint());
            facility.setLoadingDate(loadDto.getFacility().getLoadingDate());
            facility.setUnloadingDate(loadDto.getFacility().getUnloadingDate());
            load.setFacility(facility);
        }
        return load;
    }

    private LoadDto mapToDto(Load load) {
        LoadDto loadDto = new LoadDto();
        loadDto.setId(load.getId());
        loadDto.setShipperId(load.getShipperId());
        loadDto.setProductType(load.getProductType());
        loadDto.setTruckType(load.getTruckType());
        loadDto.setNoOfTrucks(load.getNoOfTrucks());
        loadDto.setWeight(load.getWeight());
        loadDto.setComment(load.getComment());
        loadDto.setDatePosted(load.getDatePosted());
        loadDto.setStatus(load.getStatus());
        loadDto.setCreatedAt(load.getCreatedAt());
        loadDto.setUpdatedAt(load.getUpdatedAt());

        if(load.getFacility()!=null){
            FacilityDto facilityDto = new FacilityDto();
            facilityDto.setLoadingPoint(load.getFacility().getLoadingPoint());
            facilityDto.setUnloadingPoint(load.getFacility().getUnloadingPoint());
            facilityDto.setLoadingDate(load.getFacility().getLoadingDate());
            facilityDto.setUnloadingDate(load.getFacility().getUnloadingDate());
            loadDto.setFacility(facilityDto);
        }
        return loadDto;
    }
}
