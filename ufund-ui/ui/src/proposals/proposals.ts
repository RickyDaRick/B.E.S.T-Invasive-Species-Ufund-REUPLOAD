import { Component, OnInit, OnDestroy, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Subscription } from 'rxjs';
import { NeedService } from '../app/need.service';
import { Need } from '../app/need.model';
import { AuthService, User } from '../app/auth.service';
import { NeedCreate } from '../need-create/need-create';

@Component({
  selector: 'app-proposals',
  standalone: true,
  imports: [CommonModule, FormsModule, NeedCreate],
  templateUrl: './proposals.html',
  styleUrls: ['./proposals.css']
})
export class ProposalsComponent implements OnInit, OnDestroy {
  user: User | null = null;
  proposals: Need[] = [];
  searchQuery = '';
  private userSub?: Subscription;

  constructor(
    private needService: NeedService,
    private authService: AuthService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.userSub = this.authService.currentUser$.subscribe(user => {
      this.user = user;
      if (user) {
        this.loadProposals();
      } else {
        this.proposals = [];
      }
      this.cdr.markForCheck();
    });
  }

  ngOnDestroy(): void {
    this.userSub?.unsubscribe();
  }

  get isManager(): boolean {
    return this.user?.role === 'manager';
  }

  loadProposals(): void {
    if (!this.user) return;
    const username = this.isManager ? undefined : this.user.username;
    this.needService.getProposals(username, this.searchQuery).subscribe({
      next: data => {
        this.proposals = data;
        this.cdr.markForCheck();
      },
      error: err => console.error('Failed to load proposals:', err)
    });
  }

  get pending(): Need[] {
    return this.proposals
      .filter(p => p.proposalStatus === 'PENDING')
      .sort((a, b) => (b.votes ?? 0) - (a.votes ?? 0));
  }

  get approved(): Need[] {
    return this.proposals.filter(p => p.proposalStatus === 'APPROVED');
  }

  get rejected(): Need[] {
    return this.proposals.filter(p => p.proposalStatus === 'REJECTED');
  }

  approve(need: Need): void {
    if (!this.isManager) return;
    this.needService.approveNeed(need.id).subscribe({
      next: () => this.loadProposals(),
      error: err => {
        console.error('Failed to approve proposal:', err);
        alert(typeof err.error === 'string' ? err.error : 'Could not approve this proposal.');
      }
    });
  }

  reject(need: Need): void {
    if (!this.isManager) return;
    if (!confirm(`Reject the proposal "${need.name}"?`)) return;
    this.needService.rejectNeed(need.id).subscribe({
      next: () => this.loadProposals(),
      error: err => {
        console.error('Failed to reject proposal:', err);
        alert(typeof err.error === 'string' ? err.error : 'Could not reject this proposal.');
      }
    });
  }

  formatGoal(need: Need): string {
    switch (need.type) {
      case 0: return `$${need.goal}`;
      case 1: return `${need.goal} hours`;
      case 2: return `${need.goal} items`;
      default: return `${need.goal}`;
    }
  }
}