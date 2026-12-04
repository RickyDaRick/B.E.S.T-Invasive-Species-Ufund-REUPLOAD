import { Component } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../app/auth.service';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-signup',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './signup.html',
  styleUrls: ['./login.css']
})
export class SignupComponent {
  username = '';
  password = '';
  confirmPassword = '';
  activationKey = '';
  role: 'user' | 'manager' = 'user';
  message = '';
  isSuccess = false;
  constructor(private authService: AuthService, private router: Router) {}
  activationKeyValid() : boolean{
    return false;
  }
  onRegister() {
    if (this.role === 'manager' && !this.activationKey) {
      this.message = 'Activation key is required for managers.';
      this.isSuccess = false;
      return;
    }
    if (this.role === 'manager' && !this.activationKeyValid()) {
      this.message = 'Invlaid activation key.';
      this.isSuccess = false;
      return;
    }
    if (this.password !== this.confirmPassword) {
      this.isSuccess = false;
      this.message = 'Passwords do not match.';
      return;
    }
    if (!(this.password.length >= 12 && this.password.split("").some(char => {
    return !/[a-zA-Z]/.test(char) && !/[0-9]/.test(char) && char !== ' ';
  }) && 
  (this.password.includes("1") || this.password.includes("2") || this.password.includes("3") || 
   this.password.includes("4") || this.password.includes("5") || this.password.includes("6") || 
   this.password.includes("7") || this.password.includes("8") || this.password.includes("9") || 
   this.password.includes("0")))
) {
    this.isSuccess = false;
    this.message = 'Passwords must have at least 12 characters, a special character, and a number.';
    return;
}
    // Call the backend via AuthService Observable
    this.authService.register(this.username, this.password, this.role).subscribe({
      next: (user) => {
        this.isSuccess = true;
        this.message = 'Account created successfully!';
        setTimeout(() => {
          this.router.navigate(['/login']);
        }, 1500);
      },
      error: (err) => {
        this.isSuccess = false;
        if (err.status === 409) {
          this.message = 'Username is already taken.';
        } else {
          this.message = 'Failed to create account. Please try again.';
        }
      }
    });
  }
  formatActivationKey(event: any) {
    let input = event.target.value.toUpperCase().replace(/[^A-Z0-9]/g, '');
    let formatted = '';
    if (input.length > 0) {
      formatted = input.substring(0, 2);
    }
    if (input.length > 2) {
      formatted += '-' + input.substring(2, 6);
    }
    if (input.length > 6) {
      formatted += '-' + input.substring(6, 10);
    }
    this.activationKey = formatted;
    event.target.value = formatted;
  }
}