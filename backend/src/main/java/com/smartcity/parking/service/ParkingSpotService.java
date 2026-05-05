package com.smartcity.parking.service;

import com.smartcity.parking.dto.ParkingSpotDto;
import com.smartcity.parking.dto.ParkingSpotRequest;
import com.smartcity.parking.exception.ResourceNotFoundException;
import com.smartcity.parking.model.ParkingSpot;
import com.smartcity.parking.model.ParkingStatus;
import com.smartcity.parking.repository.ParkingSpotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ParkingSpotService {

    private final ParkingSpotRepository parkingSpotRepository;

    @Transactional(readOnly = true)
    public List<ParkingSpotDto> findAll() {
        return parkingSpotRepository.findAll().stream()
                .map(ParkingSpotDto::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public ParkingSpotDto findById(Long id) {
        return ParkingSpotDto.fromEntity(getSpotOrThrow(id));
    }

    public ParkingSpotDto create(ParkingSpotRequest request) {
        ParkingSpot spot = ParkingSpot.builder()
                .location(request.getLocation())
                .status(request.getStatus() != null ? request.getStatus() : ParkingStatus.FREE)
                .build();
        return ParkingSpotDto.fromEntity(parkingSpotRepository.save(spot));
    }

    public ParkingSpotDto update(Long id, ParkingSpotRequest request) {
        ParkingSpot spot = getSpotOrThrow(id);
        spot.setLocation(request.getLocation());
        if (request.getStatus() != null) {
            spot.setStatus(request.getStatus());
        }
        return ParkingSpotDto.fromEntity(parkingSpotRepository.save(spot));
    }

    public void delete(Long id) {
        ParkingSpot spot = getSpotOrThrow(id);
        parkingSpotRepository.delete(spot);
    }

    private ParkingSpot getSpotOrThrow(Long id) {
        return parkingSpotRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Parking spot not found: " + id));
    }
}
