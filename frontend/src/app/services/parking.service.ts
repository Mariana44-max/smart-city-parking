import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { ParkingSpot, ParkingSpotRequest } from '../models/parking.model';

@Injectable({ providedIn: 'root' })
export class ParkingService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/parking`;

  getAll(): Observable<ParkingSpot[]> {
    return this.http.get<ParkingSpot[]>(this.baseUrl);
  }

  getById(id: number): Observable<ParkingSpot> {
    return this.http.get<ParkingSpot>(`${this.baseUrl}/${id}`);
  }

  create(payload: ParkingSpotRequest): Observable<ParkingSpot> {
    return this.http.post<ParkingSpot>(this.baseUrl, payload);
  }

  update(id: number, payload: ParkingSpotRequest): Observable<ParkingSpot> {
    return this.http.put<ParkingSpot>(`${this.baseUrl}/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
