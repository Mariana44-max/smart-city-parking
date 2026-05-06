import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ParkingService } from '../../services/parking.service';
import { ReservationService } from '../../services/reservation.service';
import { AuthService } from '../../services/auth.service';
import { ParkingSpot } from '../../models/parking.model';

@Component({
  selector: 'app-parking-list',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './parking-list.html',
})
export class ParkingList {
  private readonly parkingService = inject(ParkingService);
  private readonly reservationService = inject(ReservationService);
  private readonly auth = inject(AuthService);
  private readonly fb = inject(FormBuilder);

  readonly isAdmin = this.auth.isAdmin;

  readonly spots = signal<ParkingSpot[]>([]);
  readonly loading = signal(false);
  readonly errorMsg = signal<string | null>(null);
  readonly successMsg = signal<string | null>(null);
  readonly showForm = signal(false);
  readonly editingId = signal<number | null>(null);
  readonly reservingSpot = signal<ParkingSpot | null>(null);

  readonly form = this.fb.group({
    location: ['', [Validators.required, Validators.minLength(2)]],
    status: ['FREE'],
  });

  readonly reservationForm = this.fb.group({
    startTime: ['', Validators.required],
    endTime: ['', Validators.required],
  });

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.parkingService.getAll().subscribe({
      next: (spots) => {
        this.spots.set(spots);
        this.loading.set(false);
      },
      error: (err) => {
        this.errorMsg.set(err?.error?.message ?? 'Error al cargar parqueaderos');
        this.loading.set(false);
      },
    });
  }

  openCreate(): void {
    this.editingId.set(null);
    this.form.reset({ location: '', status: 'FREE' });
    this.showForm.set(true);
  }

  openEdit(spot: ParkingSpot): void {
    this.editingId.set(spot.id);
    this.form.reset({ location: spot.location, status: spot.status });
    this.showForm.set(true);
  }

  closeForm(): void {
    this.showForm.set(false);
    this.editingId.set(null);
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const payload = this.form.getRawValue() as { location: string; status: 'FREE' | 'OCCUPIED' };
    const editing = this.editingId();

    const op = editing
      ? this.parkingService.update(editing, payload)
      : this.parkingService.create(payload);

    op.subscribe({
      next: () => {
        this.successMsg.set(editing ? 'Parqueadero actualizado' : 'Parqueadero creado');
        this.closeForm();
        this.load();
        setTimeout(() => this.successMsg.set(null), 3000);
      },
      error: (err) => this.errorMsg.set(err?.error?.message ?? 'Error al guardar'),
    });
  }

  remove(spot: ParkingSpot): void {
    if (!confirm(`¿Eliminar parqueadero "${spot.location}"?`)) return;
    this.parkingService.delete(spot.id).subscribe({
      next: () => {
        this.successMsg.set('Parqueadero eliminado');
        this.load();
        setTimeout(() => this.successMsg.set(null), 3000);
      },
      error: (err) => this.errorMsg.set(err?.error?.message ?? 'Error al eliminar'),
    });
  }

  openReserve(spot: ParkingSpot): void {
    this.reservingSpot.set(spot);
    const now = new Date();
    const start = new Date(now.getTime() + 60 * 60 * 1000); // +1h
    const end = new Date(now.getTime() + 3 * 60 * 60 * 1000); // +3h
    this.reservationForm.reset({
      startTime: this.toLocalInput(start),
      endTime: this.toLocalInput(end),
    });
  }

  closeReserve(): void {
    this.reservingSpot.set(null);
  }

  reserve(): void {
    const spot = this.reservingSpot();
    if (!spot || this.reservationForm.invalid) return;
    const v = this.reservationForm.getRawValue() as { startTime: string; endTime: string };

    this.reservationService
      .create({
        parkingSpotId: spot.id,
        startTime: v.startTime,
        endTime: v.endTime,
      })
      .subscribe({
        next: () => {
          this.successMsg.set(`Reserva creada para ${spot.location}`);
          this.closeReserve();
          this.load();
          setTimeout(() => this.successMsg.set(null), 3000);
        },
        error: (err) => this.errorMsg.set(err?.error?.message ?? 'No se pudo reservar'),
      });
  }

  private toLocalInput(d: Date): string {
    const pad = (n: number) => String(n).padStart(2, '0');
    return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`;
  }
}
