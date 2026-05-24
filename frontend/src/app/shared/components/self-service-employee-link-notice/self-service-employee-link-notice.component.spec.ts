import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';

import { SelfServiceEmployeeLinkNoticeComponent } from './self-service-employee-link-notice.component';

@Component({
  imports: [SelfServiceEmployeeLinkNoticeComponent],
  template: `
    <app-self-service-employee-link-notice
      title="Employee profile not linked"
      description="Ask an administrator to complete the association."
      actionLabel="Retry"
      (retryPressed)="handleRetry()"
    />
  `
})
class SelfServiceEmployeeLinkNoticeHostComponent {
  readonly handleRetry = vi.fn();
}

describe('SelfServiceEmployeeLinkNoticeComponent', () => {
  it('renders title, description, neutral icon, and retry action', async () => {
    await TestBed.configureTestingModule({
      imports: [SelfServiceEmployeeLinkNoticeHostComponent]
    }).compileComponents();

    const fixture = TestBed.createComponent(SelfServiceEmployeeLinkNoticeHostComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('Employee profile not linked');
    expect(compiled.textContent).toContain('Ask an administrator to complete the association.');
    expect(compiled.querySelector('.self-service-employee-link-notice__icon .ki-profile-circle')).not.toBeNull();

    const retryButton = Array.from(compiled.querySelectorAll('button'))
      .find((button) => button.textContent?.includes('Retry')) as HTMLButtonElement | undefined;
    expect(retryButton).toBeTruthy();

    retryButton?.click();
    expect(fixture.componentInstance.handleRetry).toHaveBeenCalledTimes(1);
  });
});
