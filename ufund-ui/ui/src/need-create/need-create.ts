import { Component, ChangeDetectorRef, EventEmitter, Output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../app/auth.service';
import { HttpClient } from '@angular/common/http';  

@Component({
  imports: [FormsModule],
  selector: 'app-need-create',
  styleUrl: './need-create.css',
  templateUrl: './need-create.html',
  standalone: true,
})

export class NeedCreate {
  need = {
    name: '',
    description: '',
    goal: 0,
    location: '',
    type: 0,
    startDate: '',
    endDate: '',
    hidden: false,
    proposal: false,
    votes: 0,
    proposedBy: '',
    
  };
  
  @Output() created = new EventEmitter<void>();

  errorMessage = '';
  successMessage = '';

  constructor(
    private authService: AuthService, 
    private router: Router, 
    private http:HttpClient,
    private cdr: ChangeDetectorRef) {}

  ngOnInit(){
    if(!this.authService.isLoggedIn()){
      this.router.navigate(['/login']);
      return;
    }

    const user = this.authService.getCurrentUser();

    if(user?.role !== 'manager' && user?.role !== 'user'){
      this.router.navigate(['/']);
      return;
    }
    
    this.need.proposal = user?.role === 'user';
    this.need.votes = 0;
    this.need.proposedBy = this.need.proposal ? user!.username : '';
  }

  get isProposal(): boolean {
    return this.need.proposal;
  }

  get datesInvalid(){
    return !!this.need.startDate && !!this.need.endDate &&
      this.need.endDate < this.need.startDate;
  }

  onSubmit(){
    console.log('onSubmit ran', this.need);
    this.errorMessage = '';
    this.successMessage = '';
    this.http.post('http://localhost:8080/ufund', this.need).subscribe({
    next: ()=> {
      this.successMessage = this.isProposal
      ? `Need "${this.need.name}" proposed! A manager will review it.`
      : `Need "${this.need.name}" created!`;
      this.created.emit();
      this.cdr.detectChanges();
      },
      error: (err)=>{
        if (typeof err.error === 'string') {
          this.errorMessage = err.error;
        } else if (err.error && err.error.message) {
          this.errorMessage = err.error.message;
        } else {
          this.errorMessage = 'Invalid. Could not create need.';
        }
        this.cdr.detectChanges();
      }
    })
  }
}


