import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CupboardComponent } from './cupboard';

describe('Cupboard', () => {
  let component: CupboardComponent;
  let fixture: ComponentFixture<CupboardComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CupboardComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(CupboardComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });
  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
