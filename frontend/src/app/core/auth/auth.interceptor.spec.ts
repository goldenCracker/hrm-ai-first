import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { AuthService } from './auth.service';
import { authInterceptor } from './auth.interceptor';

describe('authInterceptor', () => {
  let httpClient: HttpClient;
  let httpTestingController: HttpTestingController;
  let authService: {
    getAccessToken: ReturnType<typeof vi.fn>;
    getValidAccessToken: ReturnType<typeof vi.fn>;
    forceLogoutForExpiredSession: ReturnType<typeof vi.fn>;
  };

  beforeEach(() => {
    authService = {
      getAccessToken: vi.fn(),
      getValidAccessToken: vi.fn(),
      forceLogoutForExpiredSession: vi.fn()
    };

    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
        {
          provide: AuthService,
          useValue: authService
        }
      ]
    });

    httpClient = TestBed.inject(HttpClient);
    httpTestingController = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTestingController.verify();
    TestBed.resetTestingModule();
  });

  it('adds bearer token when a valid token exists', () => {
    authService.getAccessToken.mockReturnValue('stored-token');
    authService.getValidAccessToken.mockReturnValue('valid-token');

    httpClient.get('/api/auth/me').subscribe();

    const request = httpTestingController.expectOne('/api/auth/me');
    expect(request.request.headers.get('Authorization')).toBe('Bearer valid-token');
    request.flush({});
  });

  it('does not add bearer token to login request', () => {
    authService.getAccessToken.mockReturnValue('stored-token');
    authService.getValidAccessToken.mockReturnValue('valid-token');

    httpClient.post('/api/auth/login', {}).subscribe();

    const request = httpTestingController.expectOne('/api/auth/login');
    expect(request.request.headers.has('Authorization')).toBe(false);
    request.flush({});
  });

  it('does not add bearer token to anonymous MFA verification requests', () => {
    authService.getAccessToken.mockReturnValue('stored-token');
    authService.getValidAccessToken.mockReturnValue('valid-token');

    httpClient.post('/api/auth/mfa/select', {}).subscribe();
    httpClient.post('/api/auth/mfa/email/verify', {}).subscribe();
    httpClient.post('/api/auth/mfa/email/resend', {}).subscribe();
    httpClient.post('/api/auth/mfa/totp/verify', {}).subscribe();

    const methodSelect = httpTestingController.expectOne('/api/auth/mfa/select');
    expect(methodSelect.request.headers.has('Authorization')).toBe(false);
    methodSelect.flush({});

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

  it('forces logout on 401 from protected APIs when a stored token exists', () => {
    authService.getAccessToken.mockReturnValue('stored-token');
    authService.getValidAccessToken.mockReturnValue('valid-token');

    httpClient.get('/api/admin/users').subscribe({
      error: () => undefined
    });

    const request = httpTestingController.expectOne('/api/admin/users');
    request.flush({}, { status: 401, statusText: 'Unauthorized' });

    expect(authService.forceLogoutForExpiredSession).toHaveBeenCalledTimes(1);
  });

  it('does not force logout on 401 from login or logout endpoints', () => {
    authService.getAccessToken.mockReturnValue('stored-token');
    authService.getValidAccessToken.mockReturnValue('valid-token');

    httpClient.post('/api/auth/login', {}).subscribe({ error: () => undefined });
    httpClient.post('/api/auth/logout', {}).subscribe({ error: () => undefined });

    const loginRequest = httpTestingController.expectOne('/api/auth/login');
    loginRequest.flush({}, { status: 401, statusText: 'Unauthorized' });

    const logoutRequest = httpTestingController.expectOne('/api/auth/logout');
    logoutRequest.flush({}, { status: 401, statusText: 'Unauthorized' });

    expect(authService.forceLogoutForExpiredSession).not.toHaveBeenCalled();
  });

  it('does not force logout on 401 when no stored token exists', () => {
    authService.getAccessToken.mockReturnValue(null);
    authService.getValidAccessToken.mockReturnValue(null);

    httpClient.get('/api/admin/users').subscribe({
      error: () => undefined
    });

    const request = httpTestingController.expectOne('/api/admin/users');
    request.flush({}, { status: 401, statusText: 'Unauthorized' });

    expect(authService.forceLogoutForExpiredSession).not.toHaveBeenCalled();
  });
});
