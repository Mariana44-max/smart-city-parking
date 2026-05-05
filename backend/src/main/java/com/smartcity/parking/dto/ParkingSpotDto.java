package com.smartcity.parking.dto;

import com.smartcity.parking.model.ParkingSpot;
import com.smartcity.parking.model.ParkingStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParkingSpotDto {
    private Long id;
    private String location;
    private ParkingStatus status;

    public static ParkingSpotDto fromEntity(ParkingSpot spot) {
        return ParkingSpotDto.builder()
                .id(spot.getId())
                .location(spot.getLocation())
                .status(spot.getStatus())
                .build();
    }
}
