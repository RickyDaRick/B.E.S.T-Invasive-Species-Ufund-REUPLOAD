import { ComponentFixture, TestBed } from '@angular/core/testing';
import { NeedCreate } from './need-create';

describe('NeedCreate', () => {
  let component: NeedCreate;
  let fixture: ComponentFixture<NeedCreate>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [NeedCreate],
    }).compileComponents();

    fixture = TestBed.createComponent(NeedCreate);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
