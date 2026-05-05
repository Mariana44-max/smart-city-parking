export type ParkingStatus = 'FREE' | 'OCCUPIED';

export interface ParkingSpot {
  id: number;
  location: string;
  status: ParkingStatus;
}

export interface ParkingSpotRequest {
  location: string;
  status?: ParkingStatus;
}
