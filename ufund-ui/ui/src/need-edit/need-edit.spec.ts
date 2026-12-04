import { ComponentFixture, TestBed } from '@angular/core/testing';
import { NeedEdit } from './need-edit';

describe('NeedEdit', () => {
  let component: NeedEdit;
  let fixture: ComponentFixture<NeedEdit>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [NeedEdit],
    }).compileComponents();

    fixture = TestBed.createComponent(NeedEdit);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
