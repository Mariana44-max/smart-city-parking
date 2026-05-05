import { Component, computed, inject, signal } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { AuthService } from '../../services/auth.service';
import { ReservationService } from '../../services/reservation.service';
import { Reservation } from '../../models/reservation.model';

@Component({
  selector: 'app-reservations',
  standalone: true,
  imports: [CommonModule, DatePipe],
  templateUrl: './reservations.html',
})
export class Reservations {
  private readonly auth = inject(AuthService);
  private readonly reservationService = inject(ReservationService);

  readonly reservations = signal<Reservation[]>([]);
  readonly loading = signal(false);
  readonly errorMsg = signal<string | null>(null);
  readonly successMsg = signal<string | null>(null);
  readonly userName = computed(() => this.auth.currentUser()?.name ?? '');

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    const user = this.auth.currentUser();
    if (!user) return;
    this.loading.set(true);
    this.reservationService.getByUser(user.userId).subscribe({
      next: (rs) => {
        this.reservations.set(rs);
        this.loading.set(false);
      },
      error: (err) => {
        this.errorMsg.set(err?.error?.message ?? 'Error al cargar reservas');
        this.loading.set(false);
      },
    });
  }

  cancel(r: Reservation): void {
    if (!confirm(`¿Cancelar la reserva en "${r.parkingSpotLocation}"?`)) return;
    this.reservationService.cancel(r.id).subscribe({
      next: () => {
        this.successMsg.set('Reserva cancelada');
        this.load();
        setTimeout(() => this.successMsg.set(null), 3000);
      },
      error: (err) => this.errorMsg.set(err?.error?.message ?? 'Error al cancelar'),
    });
  }
}
