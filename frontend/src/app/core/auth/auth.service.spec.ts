import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { AuthenticatedLoginResponse, MfaRequiredLoginResponse } from './auth.models';
import { AuthService } from './auth.service';

describe('AuthService', () => {
  let authService: AuthService;
  let httpTestingController: HttpTestingController;

  const authenticatedLoginResponse: AuthenticatedLoginResponse = {
    status: 'AUTHENTICATED',
    accessToken: 'test-token',
    tokenType: 'Bearer',
    expiresIn: 3600,
    user: {
      id: 'user-id',
      tenantId: 'tenant-id',
      email: 'user@example.com',
      userType: 'TENANT_ADMIN'
    },
    mfaChallenge: null
  };

  const emailMfaChallengeResponse: MfaRequiredLoginResponse = {
    status: 'MFA_REQUIRED',
    accessToken: null,
    tokenType: null,
    expiresIn: 0,
    user: null,
    mfaChallenge: {
      challengeId: 'challenge-id',
      method: 'EMAIL_OTP',
      expiresAt: '2026-05-20T09:30:00Z',
      resendAvailableAt: '2026-05-20T09:00:30Z',
      destinationMasked: 'u***@example.com'
    }
  };

  beforeEach(() => {
    sessionStorage.clear();

    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    });

    authService = TestBed.inject(AuthService);
    httpTestingController = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTestingController.verify();
    sessionStorage.clear();
  });

  it('stores access token after authenticated login', () => {
    authService.login('user@example.com', 'Secret1!').subscribe((response) => {
      expect(response).toEqual(authenticatedLoginResponse);
      expect(authService.getAccessToken()).toBe('test-token');
      expect(authService.getPendingMfaChallenge()).toBeNull();
    });

    const request = httpTestingController.expectOne('/api/auth/login');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({
      email: 'user@example.com',
      password: 'Secret1!'
    });
    request.flush(authenticatedLoginResponse);
  });

  it('does not store access token when login requires MFA', () => {
    authService.login('user@example.com', 'Secret1!').subscribe((response) => {
      expect(response).toEqual(emailMfaChallengeResponse);
      expect(authService.getAccessToken()).toBeNull();
      expect(authService.getPendingMfaChallenge()).toEqual(emailMfaChallengeResponse.mfaChallenge);
    });

    const request = httpTestingController.expectOne('/api/auth/login');
    expect(request.request.method).toBe('POST');
    request.flush(emailMfaChallengeResponse);
  });

  it('stores access token after email OTP verification', () => {
    authService.login('user@example.com', 'Secret1!').subscribe();
    httpTestingController.expectOne('/api/auth/login').flush(emailMfaChallengeResponse);

    authService.verifyEmailOtp('challenge-id', '123456').subscribe((response) => {
      expect(response).toEqual(authenticatedLoginResponse);
      expect(authService.getAccessToken()).toBe('test-token');
      expect(authService.getPendingMfaChallenge()).toBeNull();
    });

    const request = httpTestingController.expectOne('/api/auth/mfa/email/verify');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({
      challengeId: 'challenge-id',
      code: '123456'
    });
    request.flush(authenticatedLoginResponse);
  });

  it('updates the in-memory MFA challenge after email resend', () => {
    authService.login('user@example.com', 'Secret1!').subscribe();
    httpTestingController.expectOne('/api/auth/login').flush(emailMfaChallengeResponse);

    const resentChallengeResponse: MfaRequiredLoginResponse = {
      ...emailMfaChallengeResponse,
      mfaChallenge: {
        ...emailMfaChallengeResponse.mfaChallenge,
        resendAvailableAt: '2026-05-20T09:01:30Z'
      }
    };

    authService.resendEmailOtp('challenge-id').subscribe((response) => {
      expect(response).toEqual(resentChallengeResponse);
      expect(authService.getAccessToken()).toBeNull();
      expect(authService.getPendingMfaChallenge()).toEqual(resentChallengeResponse.mfaChallenge);
    });

    const request = httpTestingController.expectOne('/api/auth/mfa/email/resend');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ challengeId: 'challenge-id' });
    request.flush(resentChallengeResponse);
  });

  it('loads authenticated user from me endpoint', () => {
    authService.me().subscribe((user) => {
      expect(user.email).toBe('user@example.com');
    });

    const request = httpTestingController.expectOne('/api/auth/me');
    expect(request.request.method).toBe('GET');
    request.flush(authenticatedLoginResponse.user);
  });

  it('clears token and MFA challenge on logout', () => {
    authService.login('user@example.com', 'Secret1!').subscribe();
    httpTestingController.expectOne('/api/auth/login').flush(emailMfaChallengeResponse);
    sessionStorage.setItem('hrm.accessToken', 'test-token');

    authService.logout();

    expect(authService.getAccessToken()).toBeNull();
    expect(authService.getPendingMfaChallenge()).toBeNull();
  });
});
