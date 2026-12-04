import { Component, OnInit, OnDestroy, ChangeDetectorRef, NgZone } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Subscription } from 'rxjs';
import { AuthService, User } from '../app/auth.service';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule],
  styleUrls: ['../app/app.css'],
  templateUrl: './template.html'
})
export class HomeComponent implements OnInit, OnDestroy {
  currentUser: User | null = null;
  private userSub?: Subscription;
  slides = [
    { img: '../assets/plant_placeholder.webp', title: 'Protecting Local Habitats', text: 'Balancing Ecosystems, Saving Territories across New York.' },
    { img: '../assets/guided-hike_h.jpg', title: 'Volunteer Workdays', text: 'Removing invasive species and restoring native waterways together.' },
    { img: '../assets/Office-Space-Collaboration-scaled.webp', title: 'Direct Financial Aid', text: 'Micro-grants fueling essential community conservation crews.' }
  ];
  
  currentSlide = 0;
  private slideInterval: any;

  constructor(
    public authService: AuthService,
    private cdr: ChangeDetectorRef,
    private ngZone: NgZone
  ) {}

  ngOnInit() {
    this.userSub = this.authService.currentUser$.subscribe(user => {
      this.currentUser = user;
      this.cdr.detectChanges();
    });
    this.startAutoSlide();
  }
  ngOnDestroy() {
    this.stopAutoSlide();
    this.userSub?.unsubscribe();
  }

  setSlide(index: number) {
    this.currentSlide = index;
    this.resetAutoSlide();
  }
  nextSlide() {
    this.currentSlide = (this.currentSlide + 1) % this.slides.length;
    this.cdr.detectChanges();
  }
  prevSlide() {
    this.currentSlide = (this.currentSlide - 1 + this.slides.length) % this.slides.length;
    this.cdr.detectChanges();
  }

  startAutoSlide() {
    this.stopAutoSlide();
    this.slideInterval = setInterval(() => {
      this.ngZone.run(() => {
        this.nextSlide();
      });
    }, 7000);
  }
  stopAutoSlide() {
    if (this.slideInterval) {
      clearInterval(this.slideInterval);
      this.slideInterval = null;
    }
  }
  resetAutoSlide() {
    this.stopAutoSlide();
    this.startAutoSlide();
  }
}