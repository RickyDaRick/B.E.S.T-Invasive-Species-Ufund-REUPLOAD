import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { NeedService } from '../app/need.service';
import { Need } from '../app/need.model';
import { AuthService } from '../app/auth.service';

@Component({
  selector: 'app-cupboard',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './cupboard.html',
  styleUrls: ['./cupboard.css']
})

export class CupboardComponent implements OnInit {
  needs: Need[] = [];
  searchQuery: string = '';
  selectedFilter: string = 'none';
  constructor(
    private needService: NeedService,
    public authService: AuthService,
    private cdr: ChangeDetectorRef
  ) {}
  
  ngOnInit(): void {
    this.loadNeeds();
  }
  loadNeeds(): void {
    const query = this.searchQuery && this.searchQuery.trim() !== '' ? this.searchQuery : undefined;
    this.needService.getNeeds(this.searchQuery).subscribe({
      next: (data) => {
        this.needs = data;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Failed to fetch needs:', err);
      }
    });
  }
  onSearch(): void {
    this.loadNeeds();
  }
  onLogout() {
    this.authService.logout();
  }
  getCardBackgroundColor(type: number, hidden: boolean, proposal: boolean): string {
    if (hidden){
      return '#969696';
    }
    else if (proposal){
      return '#209bcfff';
    }
    else{
      switch (type) {
        case 2: return '#9cbba0ff';
        case 1: return '#dacd8bff';
        case 0: return '#bbab9c';
        default: return '#bbab9c';
      }
    }
  }
  getBorder(hidden:boolean){
      if(hidden){
        return '2px dashed white'
      }
      else
        return 'none';
  }
  get isManager(): boolean {
    return this.authService.getCurrentUser()?.role === 'manager';
  }
  get visibleNeeds(): Need[] {
    const active = this.needs.filter(n => n.proposalStatus !== 'REJECTED');
    let filtered = this.isManager
      ? [...active]
      : active.filter(n => !n.hidden);
    switch (this.selectedFilter) {
      case 'price':
        filtered = filtered.filter(n => n.type === 0 && !n.proposal);
        break;
      case 'hours':
        filtered = filtered.filter(n => n.type === 1 && !n.proposal);
        break;
      case 'items':
        filtered = filtered.filter(n => n.type === 2 && !n.proposal);
        break;
      case 'proposal':
        filtered = filtered.filter(n => n.proposal === true);
        break;
      case 'hidden':
        filtered = filtered.filter(n => n.hidden === true);
        break;
      case 'none':
      default:
        break;
    }
    if (this.isManager) {
      return filtered.sort((a, b) => (b.votes ?? 0) - (a.votes ?? 0));
    }
    return filtered;
  }
  get hasProposals(): boolean {
    return this.visibleNeeds.some(need => need.proposal);
  }
  toggleHidden(need: Need, event: Event): void {
    event.stopPropagation();
    event.preventDefault();
    if (!this.isManager) return;
    const updated: Need = { ...need, hidden: !need.hidden };
    this.needService.updateNeed(need.id, updated).subscribe({
      next: (saved) => {
        this.needs = this.needs.map(n => (n.id === saved.id ? saved : n));
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Failed to update need visibility:', err);
      }
    });
  }

  getProgressPercent(need: Need): number {
    if(!need.goal || need.goal <= 0)
      return 0;
    const percent = ((need.progress ?? 0) / need.goal) * 100;
    return Math.min(100, Math.max(0, percent));
  }

  isOverGoal(need: Need): boolean {
    return need.goal > 0 && (need.progress ?? 0) >= need.goal;
  }

  formatAmount(type: number, value:number): string {
    const v = +(value ?? 0).toFixed(2);
    switch(type){
      case 0: return `$${value ?? 0}`;
      case 1: return `${value ?? 0} hours`;
      case 2: return `${value ?? 0} items`;
      default: return `${value ?? 0}`;
    }
  }

  toggleBasket(need: Need, event: Event): void {
    event.stopPropagation();
    event.preventDefault();
    const user = this.authService.getCurrentUser();
    if (!user) return;
    const basket = user.basket ?? [];
    const updated = basket.includes(need.id)
      ? basket.filter(id => id !== need.id)
      : [...basket, need.id];
    this.authService.saveBasket(updated).subscribe({
      next: () => this.cdr.detectChanges(),
      error: (err) => console.error('Failed to save basket:', err)
    });
  }

  isInBasket(need: Need): boolean {
    return this.authService.getCurrentUser()?.basket?.includes(need.id) ?? false;
  }
  hasVoted(need: Need): boolean {
    const username = this.authService.getCurrentUser()?.username;
    return !!username && (need.voters ?? []).includes(username);
  }

  vote(need: Need, event: Event): void {
    event.stopPropagation();
    event.preventDefault();
    const username = this.authService.getCurrentUser()?.username;
    if (!username || this.hasVoted(need)) return;
    this.needService.vote(need.id, username).subscribe({
      next: (saved) => {
        this.needs = this.needs.map(n => (n.id === saved.id ? saved : n));
        this.cdr.detectChanges();
      },
      error: (err) => console.error('Failed to vote:', err)
    });
  }

  approve(need: Need, event: Event): void {
    event.stopPropagation();
    event.preventDefault();
    if (!this.isManager) return;
    this.needService.approveNeed(need.id).subscribe({
      next: (saved) => {
        this.needs = this.needs.map(n => (n.id === saved.id ? saved : n));
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Failed to approve need:', err);
        alert(typeof err.error === 'string' ? err.error : 'Could not approve this need.');
      }
    });
  }

  reject(need: Need, event: Event): void {
    event.stopPropagation();
    event.preventDefault();
    if (!this.isManager) return;
    if (!confirm(`Reject the proposal "${need.name}"?`)) return;
    this.needService.rejectNeed(need.id).subscribe({
      next: (saved) => {
        this.needs = this.needs.map(n => (n.id === saved.id ? saved : n));
        this.cdr.detectChanges();
      },
      error: (err) => console.error('Failed to reject need:', err)
    });
  }
}