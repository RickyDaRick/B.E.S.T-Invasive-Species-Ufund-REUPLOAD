import { Component, ChangeDetectorRef, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthService } from '../app/auth.service';
import { NeedService } from '../app/need.service';
import { Need } from '../app/need.model';

@Component({
  imports: [FormsModule],
  selector: 'app-need-edit',
  styleUrl: './need-edit.css',
  templateUrl: './need-edit.html',
  standalone: true,
})
export class NeedEdit implements OnInit {
  need: Need = {
    id: 0,
    name: '',
    description: '',
    progress: 0,
    goal: 0,
    location: '',
    startDate: '',
    endDate: '',
    type: 0,
    hidden: false,
    proposal: false,
    votes: 0,
  };

  errorMessage = '';
  successMessage = '';
  showDeleteDialog = false;

  constructor(
    private authService: AuthService,
    private router: Router,
    private route: ActivatedRoute,
    private needService: NeedService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit() {
    if(!this.authService.isLoggedIn()){
      this.router.navigate(['/login']);
      return;
    }

    const user = this.authService.getCurrentUser();

    if(user?.role !== 'manager'){
      this.router.navigate(['/']);
    } 

    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.needService.getNeed(id).subscribe({
      next: (loaded) => {
        this.need = loaded;
        this.cdr.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Could not load that need.';
        this.cdr.detectChanges();
      }
    });
   }

  get datesInvalid() {
    return !!this.need.startDate && !!this.need.endDate &&
      this.need.endDate < this.need.startDate;
  }

  openDeleteDialog() {
    this.showDeleteDialog = true;
  }

  cancelDelete() {
   this.showDeleteDialog = false;
  }

  onTypeChange(): void {
  if (this.need.type !== 1) {
    this.need.startDate = undefined;
    this.need.endDate = undefined;
  }
}

  onSubmit() {
    this.errorMessage = '';
    this.successMessage = '';
    this.needService.updateNeed(this.need.id, this.need).subscribe({
      next: () => {
        this.successMessage = `Need "${this.need.name}" updated!`;
        this.cdr.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Invalid. Could not save changes.';
        this.cdr.detectChanges();
      }
    });
  }

onDelete() {
  this.showDeleteDialog = false;
  this.needService.deleteNeed(this.need.id).subscribe({
    next: () => this.router.navigate(['/cupboard']),
    error: () => {
      this.errorMessage = 'Could not delete the need.';
      this.cdr.detectChanges();
    }
  });
}
}