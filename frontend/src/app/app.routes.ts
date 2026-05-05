import { Routes } from '@angular/router';
import { authGuard, publicOnlyGuard } from './guards/auth.guard';

export const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    redirectTo: 'parking',
  },
  {
    path: 'login',
    canActivate: [publicOnlyGuard],
    loadComponent: () =>
      import('./components/login/login').then((m) => m.Login),
  },
  {
    path: 'register',
    canActivate: [publicOnlyGuard],
    loadComponent: () =>
      import('./components/register/register').then((m) => m.Register),
  },
  {
    path: 'parking',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./components/parking-list/parking-list').then((m) => m.ParkingList),
  },
  {
    path: 'reservations',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./components/reservations/reservations').then((m) => m.Reservations),
  },
  { path: '**', redirectTo: 'parking' },
];
