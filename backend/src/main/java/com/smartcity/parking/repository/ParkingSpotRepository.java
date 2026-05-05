package com.smartcity.parking.repository;

import com.smartcity.parking.model.ParkingSpot;
import com.smartcity.parking.model.ParkingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ParkingSpotRepository extends JpaRepository<ParkingSpot, Long> {

    List<ParkingSpot> findByStatus(ParkingStatus status);
}
