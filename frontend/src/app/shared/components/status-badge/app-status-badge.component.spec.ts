import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AppStatusBadgeComponent } from './app-status-badge.component';

describe('AppStatusBadgeComponent', () => {
  let fixture: ComponentFixture<AppStatusBadgeComponent>;
  let component: AppStatusBadgeComponent;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AppStatusBadgeComponent]
    }).compileComponents();

    fixture = TestBed.createComponent(AppStatusBadgeComponent);
    component = fixture.componentInstance;
  });

  it('renders the provided label and tone', () => {
    component.label = 'Approvata';
    component.tone = 'success';
    fixture.detectChanges();

    const badge = fixture.nativeElement.querySelector('.app-status-badge') as HTMLSpanElement;
    expect(badge.textContent?.trim()).toBe('Approvata');
    expect(badge.getAttribute('data-status-tone')).toBe('success');
  });

  it('renders the optional dot and md size variant', () => {
    component.label = 'Inviata';
    component.tone = 'info';
    component.showDot = true;
    component.size = 'md';
    fixture.detectChanges();

    const badge = fixture.nativeElement.querySelector('.app-status-badge') as HTMLSpanElement;
    expect(badge.classList.contains('app-status-badge--md')).toBe(true);
    expect(badge.querySelector('.app-status-badge__dot')).not.toBeNull();
  });
});
