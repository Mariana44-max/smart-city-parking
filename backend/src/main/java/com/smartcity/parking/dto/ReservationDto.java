package com.smartcity.parking.dto;

import com.smartcity.parking.model.Reservation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationDto {
    private Long id;
    private Long userId;
    private String userName;
    private Long parkingSpotId;
    private String parkingSpotLocation;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    public static ReservationDto fromEntity(Reservation r) {
        return ReservationDto.builder()
                .id(r.getId())
                .userId(r.getUser().getId())
                .userName(r.getUser().getName())
                .parkingSpotId(r.getParkingSpot().getId())
                .parkingSpotLocation(r.getParkingSpot().getLocation())
                .startTime(r.getStartTime())
                .endTime(r.getEndTime())
                .build();
    }
}
