import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { LeaveRequestAdministrationService } from '../leave-request-administration/leave-request-administration.service';
import { MyLeaveRequestFormComponent } from './my-leave-request-form.component';

describe('MyLeaveRequestFormComponent', () => {
  beforeEach(async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    await TestBed.configureTestingModule({
      imports: [MyLeaveRequestFormComponent],
      providers: [
        provideRouter([]),
        {
          provide: AuthService,
          useValue: {
            loadAuthenticatedUser: () => of({
              id: 'user-1',
              tenantId: 'tenant-1',
              email: 'employee@example.com',
              userType: 'TENANT_USER',
              permissions: ['TENANT.LEAVE_REQUEST.CREATE']
            })
          }
        },
        {
          provide: LeaveRequestAdministrationService,
          useValue: {
            findLeaveRequestTypeLookups: vi.fn(() => of({
              content: [
                {
                  id: 'type-1',
                  code: 'FERIE',
                  name: 'Ferie'
                }
              ],
              page: 0,
              size: 25,
              totalElements: 1,
              totalPages: 1,
              first: true,
              last: true
            }))
          }
        }
      ]
    }).compileComponents();
  });

  afterEach(() => {
    window.localStorage.removeItem('hrflow.language');
    TestBed.resetTestingModule();
  });

  it('renders the self-service form with submit disabled when self-service APIs are missing', () => {
    const fixture = TestBed.createComponent(MyLeaveRequestFormComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('Invio richiesta non ancora disponibile');

    const submitButton = Array.from(compiled.querySelectorAll('button'))
      .find((button) => button.textContent?.includes('Invia richiesta')) as HTMLButtonElement | undefined;

    expect(submitButton?.disabled).toBe(true);
  });

  it('validates required fields and date range', () => {
    const fixture = TestBed.createComponent(MyLeaveRequestFormComponent);
    const component = fixture.componentInstance as any;

    fixture.detectChanges();

    component.form.controls.leaveRequestTypeId.markAsTouched();
    component.form.controls.startDate.markAsTouched();
    component.form.controls.endDate.markAsTouched();
    fixture.detectChanges();

    expect(component.validationMessage('leaveRequestTypeId')).toBe('Campo obbligatorio.');
    expect(component.validationMessage('startDate')).toBe('Campo obbligatorio.');
    expect(component.validationMessage('endDate')).toBe('Campo obbligatorio.');

    component.form.controls.startDate.setValue('2026-05-20');
    component.form.controls.endDate.setValue('2026-05-19');
    component.form.controls.endDate.markAsTouched();
    component.form.updateValueAndValidity();
    fixture.detectChanges();

    expect(component.validationMessage('endDate')).toBe('La data fine deve essere uguale o successiva alla data inizio.');
  });

  it('validates the notes max length', () => {
    const fixture = TestBed.createComponent(MyLeaveRequestFormComponent);
    const component = fixture.componentInstance as any;

    fixture.detectChanges();

    component.form.controls.notes.setValue('x'.repeat(1001));
    component.form.controls.notes.markAsTouched();
    component.form.updateValueAndValidity();
    fixture.detectChanges();

    expect(component.notesErrorText()).toBe('Il valore supera la lunghezza massima consentita.');
  });

  it('uses the authenticated tenant when loading leave request type options', () => {
    const fixture = TestBed.createComponent(MyLeaveRequestFormComponent);
    const component = fixture.componentInstance as any;
    const service = TestBed.inject(LeaveRequestAdministrationService) as unknown as {
      findLeaveRequestTypeLookups: ReturnType<typeof vi.fn>;
    };

    fixture.detectChanges();
    component.leaveRequestTypeLookup({ page: 0, size: 25, search: 'fe' });

    expect(service.findLeaveRequestTypeLookups).toHaveBeenCalledWith({ page: 0, size: 25, search: 'fe' }, 'tenant-1');
  });
});
