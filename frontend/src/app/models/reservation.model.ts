export interface Reservation {
  id: number;
  userId: number;
  userName: string;
  parkingSpotId: number;
  parkingSpotLocation: string;
  startTime: string;
  endTime: string;
}

export interface ReservationRequest {
  parkingSpotId: number;
  startTime: string;
  endTime: string;
}
