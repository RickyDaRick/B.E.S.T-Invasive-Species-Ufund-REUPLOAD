import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { catchError, forkJoin, of } from 'rxjs';
import { NeedService } from '../app/need.service';
import { Need } from '../app/need.model';
import { AuthService } from '../app/auth.service';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-basket',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './basket.html',
  styleUrls: ['./basket.css']
})
export class BasketComponent implements OnInit {
  needs: Need[] = [];
  amounts: Record<number, number> = {};
  submitting = false;
  errorMessage = '';
  successMessage = '';
  dialog: {
  title: string;
  lines: string[];
  confirmLabel: string;
  action: () => void;
} | null = null;
  editingId: number | null = null;
  draftAmount: number | null = null;

  constructor(
    private needService: NeedService,
    private authService: AuthService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    const basket = this.authService.getCurrentUser()?.basket ?? [];
    if (basket.length === 0) {
      this.needs = [];
      return;
    }
    forkJoin(
      basket.map(id => this.needService.getNeed(id).pipe(catchError(() => of(null))))
    ).subscribe({
    next: results => {
      this.needs = results.filter((need): need is Need => need !== null);
      if (this.needs.length !== basket.length) {
        this.errorMessage = 'Some saved needs are no longer available and were skipped.';
      }
      this.authService.getBasketAmounts().subscribe({
        next: saved => {
          this.amounts = { ...saved };
          this.cdr.detectChanges();
        },
        error: () => this.cdr.detectChanges()
      });
      this.cdr.detectChanges();
    },
    error: () => {
      this.needs = [];
      this.errorMessage = 'Could not load your basket. Please try again.';
      this.cdr.detectChanges();
    }
  });
}

  get canCheckout(): boolean {
  return this.needs.length > 0 &&
    this.needs.every(n => this.amounts[n.id] > 0) &&
    !this.submitting;
  }

  checkout(): void {
  if (!this.canCheckout) return;

  if (this.hasSurplus) {
    this.dialog = {
      title: 'Extra items',
      lines: this.needs
        .filter(n => this.getSurplus(n) > 0)
        .map(n => `${n.name}: ${this.formatAmount(n.type, this.getSurplus(n))} over the goal`),
      confirmLabel: 'Donate anyway',
      action: () => this.submitDonations()
    };
    return;
  }
  this.submitDonations();
}

  private submitDonations(): void {
  this.submitting = true;
  this.errorMessage = '';
  this.successMessage = '';

  const calls = this.needs.map(n =>
    this.needService.donate(n.id, this.amounts[n.id]));

  forkJoin(calls).subscribe({
    next: () => {
      this.authService.saveBasket([]).subscribe({
        next: () => {
          this.needs = [];
          this.amounts = {};
          this.successMessage = 'Thank you for your donation!';
          this.submitting = false;
          this.cdr.detectChanges();
        },
        error: () => {
          this.successMessage = 'Donation recorded, but your basket could not be cleared.';
          this.submitting = false;
          this.cdr.detectChanges();
        }
      });
    },
    error: () => {
      this.errorMessage = 'Something went wrong. Some donations may have gone through, so please check before retrying.';
      this.submitting = false;
      this.cdr.detectChanges();
    }
  });
}

  formatAmount(type: number, value: number): string {
    const v = +(value ?? 0).toFixed(2);
    switch (type) {
      case 0: return `$${v}`;
      case 1: return `${v} hours`;
      case 2: return `${v} items`;
      default: return `${v}`;
    }
  }

  removeFromBasket(need: Need, event: Event): void {
    event.stopPropagation();
    event.preventDefault();
    const basket = this.authService.getCurrentUser()?.basket ?? [];
    const updated = basket.filter(id => id !== need.id);
    this.authService.saveBasket(updated).subscribe({
      next: () => {
        this.needs = this.needs.filter(item => item.id !== need.id);
        this.cdr.detectChanges();
      },
      error: err => console.error('Failed to remove need from basket:', err)
    });
  }

  clearBasket(): void {
    const basket = this.authService.getCurrentUser()?.basket ?? [];
    if (basket.length === 0) return;
    this.dialog = {
    title: 'Clear basket?',
    lines: ['Everything will be removed from your basket.'],
    confirmLabel: 'Clear basket',
    action: () => {
      this.authService.saveBasket([]).subscribe({
        next: () => {
        this.needs = [];
        this.amounts = {};
        this.cdr.detectChanges();
        },
        error: err => console.error('Failed to clear basket:', err)
      });
    }
  };
}

  getCardBackgroundColor(type: number): string {
    switch (type) {
      case 2: return '#9cbba0ff';
      case 1: return '#dacd8bff';
      default: return '#bbab9c';
    }
  }
  getSurplus(need: Need): number {
    const amount = this.amounts[need.id] ?? 0;
    const over = (need.progress ?? 0) + amount - need.goal;
    return over > 0 ? +over.toFixed(2) : 0;
  }

  get hasSurplus(): boolean {
    return this.needs.some(n => this.getSurplus(n) > 0);
  }

  closeDialog(): void {
    this.dialog = null;
  }

  confirmDialog(): void {
    const action = this.dialog?.action;
    this.dialog = null;
    action?.();
  }

  startEdit(need: Need, event: Event): void {
    event.stopPropagation();
    this.errorMessage = '';
    this.editingId = need.id;
    this.draftAmount = this.amounts[need.id] ?? null;
  }

  saveEdit(need: Need, event: Event): void {
    event.stopPropagation();

    const value = Number(this.draftAmount);
    if (!this.draftAmount || !Number.isFinite(value) || value <= 0) {
      this.errorMessage = 'Please enter an amount greater than 0.';
      return;
    }

    this.authService.saveBasketAmount(need.id, value).subscribe({
      next: () => {
        this.errorMessage = '';
        this.amounts[need.id] = value;
        this.editingId = null;
        this.draftAmount = null;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Save amount failed:', err);
        this.errorMessage = `Could not save the amount (status ${err.status}).`;
        this.cdr.detectChanges();
      }
    }); 
  }

  cancelEdit(event: Event): void {
    event.stopPropagation();
    this.errorMessage = '';
    this.editingId = null;
    this.draftAmount = null;
  }
}
