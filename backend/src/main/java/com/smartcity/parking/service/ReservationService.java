package com.smartcity.parking.service;

import com.smartcity.parking.dto.ReservationDto;
import com.smartcity.parking.dto.ReservationRequest;
import com.smartcity.parking.exception.ResourceNotFoundException;
import com.smartcity.parking.model.ParkingSpot;
import com.smartcity.parking.model.ParkingStatus;
import com.smartcity.parking.model.Reservation;
import com.smartcity.parking.model.User;
import com.smartcity.parking.repository.ParkingSpotRepository;
import com.smartcity.parking.repository.ReservationRepository;
import com.smartcity.parking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ParkingSpotRepository parkingSpotRepository;
    private final UserRepository userRepository;

    public ReservationDto create(String userEmail, ReservationRequest request) {
        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new IllegalArgumentException("endTime must be after startTime");
        }

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userEmail));

        ParkingSpot spot = parkingSpotRepository.findById(request.getParkingSpotId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Parking spot not found: " + request.getParkingSpotId()));

        if (spot.getStatus() == ParkingStatus.OCCUPIED) {
            throw new IllegalStateException(
                    "Parking spot " + spot.getId() + " is already OCCUPIED");
        }

        spot.setStatus(ParkingStatus.OCCUPIED);
        parkingSpotRepository.save(spot);

        Reservation reservation = Reservation.builder()
                .user(user)
                .parkingSpot(spot)
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .build();

        return ReservationDto.fromEntity(reservationRepository.save(reservation));
    }

    @Transactional(readOnly = true)
    public List<ReservationDto> findByUserId(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found: " + userId);
        }
        return reservationRepository.findByUserId(userId).stream()
                .map(ReservationDto::fromEntity)
                .toList();
    }

    public void delete(String currentUserEmail, Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Reservation not found: " + reservationId));

        if (!reservation.getUser().getEmail().equals(currentUserEmail)) {
            throw new AccessDeniedException("You can only cancel your own reservations");
        }

        ParkingSpot spot = reservation.getParkingSpot();
        spot.setStatus(ParkingStatus.FREE);
        parkingSpotRepository.save(spot);

        reservationRepository.delete(reservation);
    }
}
