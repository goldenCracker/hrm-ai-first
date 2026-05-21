import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { authInterceptor } from './auth.interceptor';

describe('authInterceptor', () => {
  let httpClient: HttpClient;
  let httpTestingController: HttpTestingController;

  beforeEach(() => {
    sessionStorage.clear();

    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting()
      ]
    });

    httpClient = TestBed.inject(HttpClient);
    httpTestingController = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTestingController.verify();
    sessionStorage.clear();
  });

  it('adds bearer token when token exists', () => {
    sessionStorage.setItem('hrm.accessToken', 'test-token');

    httpClient.get('/api/auth/me').subscribe();

    const request = httpTestingController.expectOne('/api/auth/me');
    expect(request.request.headers.get('Authorization')).toBe('Bearer test-token');
    request.flush({});
  });

  it('does not add bearer token to login request', () => {
    sessionStorage.setItem('hrm.accessToken', 'test-token');

    httpClient.post('/api/auth/login', {}).subscribe();

    const request = httpTestingController.expectOne('/api/auth/login');
    expect(request.request.headers.has('Authorization')).toBe(false);
    request.flush({});
  });

  it('does not add bearer token to anonymous MFA verification requests', () => {
    sessionStorage.setItem('hrm.accessToken', 'test-token');

    httpClient.post('/api/auth/mfa/email/verify', {}).subscribe();
    httpClient.post('/api/auth/mfa/email/resend', {}).subscribe();
    httpClient.post('/api/auth/mfa/totp/verify', {}).subscribe();

    const emailVerify = httpTestingController.expectOne('/api/auth/mfa/email/verify');
    expect(emailVerify.request.headers.has('Authorization')).toBe(false);
    emailVerify.flush({});

    const emailResend = httpTestingController.expectOne('/api/auth/mfa/email/resend');
    expect(emailResend.request.headers.has('Authorization')).toBe(false);
    emailResend.flush({});

    const totpVerify = httpTestingController.expectOne('/api/auth/mfa/totp/verify');
    expect(totpVerify.request.headers.has('Authorization')).toBe(false);
    totpVerify.flush({});
  });
});
