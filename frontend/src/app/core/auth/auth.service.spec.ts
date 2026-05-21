import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import {
  AuthenticatedLoginResponse,
  MfaRequiredLoginResponse,
  MfaStatusResponse,
  MfaTotpSetupResponse
} from './auth.models';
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

  const mfaStatusResponse: MfaStatusResponse = {
    authenticationMethodCode: 'PASSWORD_ONLY',
    authenticationMethodName: 'Password',
    loginMethod: 'PASSWORD_ONLY',
    mfaRequired: false,
    stateConsistent: true,
    strongAuthenticationRequired: false,
    emailOtpEnabled: false,
    appOtpEnabled: false,
    totpConfigured: false,
    totpConfirmed: false,
    canEnableEmailOtp: true,
    canDisableEmailOtp: false,
    canSetupTotp: true,
    canDisableTotp: false,
    canRevokeTrustedDevices: true,
    trustedDeviceCount: 1,
    totpConfirmedAt: null,
    mfaResetAt: null,
    mfaResetByUserId: null,
    mfaResetByEmail: null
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

    authService.verifyEmailOtp('challenge-id', '123456', true).subscribe((response) => {
      expect(response).toEqual(authenticatedLoginResponse);
      expect(authService.getAccessToken()).toBe('test-token');
      expect(authService.getPendingMfaChallenge()).toBeNull();
    });

    const request = httpTestingController.expectOne('/api/auth/mfa/email/verify');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({
      challengeId: 'challenge-id',
      code: '123456',
      rememberDevice: true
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

  it('requests current MFA status', () => {
    authService.getMfaStatus().subscribe((response) => {
      expect(response).toEqual(mfaStatusResponse);
    });

    const request = httpTestingController.expectOne('/api/my/mfa');
    expect(request.request.method).toBe('GET');
    request.flush(mfaStatusResponse);
  });

  it('updates email OTP self-service state', () => {
    authService.updateEmailOtp(true).subscribe((response) => {
      expect(response.emailOtpEnabled).toBe(true);
    });

    const request = httpTestingController.expectOne('/api/my/mfa/email-otp');
    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toEqual({ enabled: true });
    request.flush({ ...mfaStatusResponse, emailOtpEnabled: true, canDisableEmailOtp: true });
  });

  it('starts TOTP setup and confirms the code', () => {
    const setupResponse: MfaTotpSetupResponse = {
      secret: 'SECRET123',
      provisioningUri: 'otpauth://totp/HRflow:user@example.com?secret=SECRET123',
      issuer: 'HRflow',
      account: 'user@example.com',
      algorithm: 'SHA1',
      digits: 6,
      periodSeconds: 30
    };

    authService.startTotpSetup().subscribe((response) => {
      expect(response).toEqual(setupResponse);
    });
    authService.confirmTotpSetup('123456').subscribe((response) => {
      expect(response.confirmed).toBe(true);
    });

    const setupRequest = httpTestingController.expectOne('/api/my/mfa/totp/setup');
    expect(setupRequest.request.method).toBe('POST');
    setupRequest.flush(setupResponse);

    const confirmRequest = httpTestingController.expectOne('/api/my/mfa/totp/confirm');
    expect(confirmRequest.request.method).toBe('POST');
    expect(confirmRequest.request.body).toEqual({ code: '123456' });
    confirmRequest.flush({ confirmed: true, confirmedAt: '2026-05-21T10:15:30Z' });
  });

  it('revokes trusted devices through the self-service endpoint', () => {
    authService.revokeTrustedDevices().subscribe((response) => {
      expect(response.trustedDeviceCount).toBe(0);
    });

    const request = httpTestingController.expectOne('/api/my/mfa/trusted-devices');
    expect(request.request.method).toBe('DELETE');
    request.flush({ ...mfaStatusResponse, trustedDeviceCount: 0 });
  });

  it('calls backend logout without mutating local state by itself', () => {
    authService.logoutRequest().subscribe();

    const request = httpTestingController.expectOne('/api/auth/logout');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({});
    request.flush(null);
  });
});
