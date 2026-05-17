import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { of } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { MyLeaveRequestsComponent } from './my-leave-requests.component';

@Component({
  template: ''
})
class DummyRouteComponent {}

describe('MyLeaveRequestsComponent', () => {
  beforeEach(async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    await TestBed.configureTestingModule({
      imports: [MyLeaveRequestsComponent],
      providers: [
        provideRouter([
          {
            path: 'my',
            children: [
              { path: 'leave-requests', component: DummyRouteComponent },
              { path: 'leave-requests/new', component: DummyRouteComponent }
            ]
          }
        ]),
        {
          provide: AuthService,
          useValue: {
            loadAuthenticatedUser: () => of({
              id: 'user-1',
              tenantId: 'tenant-1',
              email: 'employee@example.com',
              userType: 'TENANT_USER',
              permissions: ['TENANT.LEAVE_REQUEST.READ', 'TENANT.LEAVE_REQUEST.CREATE']
            })
          }
        }
      ]
    }).compileComponents();
  });

  afterEach(() => {
    window.localStorage.removeItem('hrflow.language');
    TestBed.resetTestingModule();
  });

  it('renders the self-service entry point and opens the new request form', () => {
    const fixture = TestBed.createComponent(MyLeaveRequestsComponent);
    const router = TestBed.inject(Router);
    const navigateSpy = vi.spyOn(router, 'navigate').mockResolvedValue(true);

    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('Le mie richieste');
    expect(compiled.textContent).toContain('Consultazione richieste personali non ancora disponibile');

    const createButton = Array.from(compiled.querySelectorAll('button'))
      .find((button) => button.textContent?.includes('Nuova richiesta')) as HTMLButtonElement | undefined;

    expect(createButton).toBeTruthy();
    createButton?.click();

    expect(navigateSpy).toHaveBeenCalledWith(['/my/leave-requests/new']);
  });

  it('hides the create action when create permission is missing', async () => {
    TestBed.resetTestingModule();
    window.localStorage.setItem('hrflow.language', 'it');

    await TestBed.configureTestingModule({
      imports: [MyLeaveRequestsComponent],
      providers: [
        provideRouter([
          {
            path: 'my',
            children: [
              { path: 'leave-requests', component: DummyRouteComponent },
              { path: 'leave-requests/new', component: DummyRouteComponent }
            ]
          }
        ]),
        {
          provide: AuthService,
          useValue: {
            loadAuthenticatedUser: () => of({
              id: 'user-1',
              tenantId: 'tenant-1',
              email: 'employee@example.com',
              userType: 'TENANT_USER',
              permissions: ['TENANT.LEAVE_REQUEST.READ']
            })
          }
        }
      ]
    }).compileComponents();

    const fixture = TestBed.createComponent(MyLeaveRequestsComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('button')).toBeNull();
    expect(compiled.textContent).toContain('La creazione resta nascosta quando manca il permesso dedicato.');
  });
});
