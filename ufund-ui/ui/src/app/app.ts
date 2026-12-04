import { Component, OnInit, OnDestroy, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterOutlet, RouterLink } from '@angular/router';
import { Subscription } from 'rxjs';
import { AuthService } from './auth.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterLink],
  templateUrl: './app.html',
  styleUrls: ['./app.css']
})
export class App implements OnInit, OnDestroy {
  private userSub?: Subscription;
  private publicRoutes = ['/', '/login', '/signup'];

  constructor(
    public authService: AuthService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}
  ngOnInit(): void {
    this.userSub = this.authService.currentUser$.subscribe(user => {
      const currentPath = this.router.url.split('?')[0];
      if (!user && !this.publicRoutes.includes(currentPath)) {
        this.router.navigate(['/']);
      }
      this.cdr.detectChanges();
    });
  }
  ngOnDestroy(): void {
    this.userSub?.unsubscribe();
  }
  onLogout(): void {
    this.authService.logout().subscribe({
      next: () => {
        this.cdr.detectChanges();
        this.router.navigate(['/']);
      },
      error: () => {
        this.cdr.detectChanges();
        this.router.navigate(['/']);
      }
    });
  }
}