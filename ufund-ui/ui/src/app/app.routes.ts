import { CanActivateFn, Router, Routes } from '@angular/router';
import { Login } from '../login/login';
import { SignupComponent } from '../login/signup';
import { HomeComponent } from '../home/home';
import { NeedCreate } from '../need-create/need-create';
import { CupboardComponent } from '../cupboard/cupboard';
import { NeedEdit } from '../need-edit/need-edit';
import { BasketComponent } from '../basket/basket';
import { ProposalsComponent } from '../proposals/proposals';
import { AuthService } from './auth.service';
import { inject } from '@angular/core';
import { map } from 'rxjs';

const authGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);
  if (authService.isLoggedIn()) {
    return true;
  }
  return authService.checkSession().pipe(
    map(user => (user ? true : router.createUrlTree(['/'])))
  );
};

export const routes: Routes = [
  { path: '', component: HomeComponent },
  { path: 'login', component: Login },
  { path: 'signup', component: SignupComponent },
  { path: 'cupboard', component: CupboardComponent},
  { path: 'needs/new', component: NeedCreate },
  { path: 'needs/:id/edit', component: NeedEdit },
  { path: 'basket', component: BasketComponent },
  { path: 'proposals', component: ProposalsComponent },
  { path: '**', redirectTo: '/', pathMatch: 'full' },
];