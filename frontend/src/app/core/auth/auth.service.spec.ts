import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';

import {
  AuthenticatedLoginResponse,
  MfaRequiredLoginResponse,
  MfaStatusResponse,
  MfaMethod,
  MfaTotpSetupResponse
} from './auth.models';
import { AuthService } from './auth.service';
import { I18nService } from '../i18n/i18n.service';
import { NotificationService } from '../../shared/feedback/notification.service';

describe('AuthService', () => {
  let httpTestingController: HttpTestingController;
  let router: { navigateByUrl: ReturnType<typeof vi.fn> };
  let notificationService: { warning: ReturnType<typeof vi.fn> };

  const baseTime = new Date('2026-05-21T10:00:00Z');
  const validAccessToken = createJwt({ exp: toUnixSeconds(baseTime) + 300 });
  const expiredAccessToken = createJwt({ exp: toUnixSeconds(baseTime) - 30 });
  const noExpAccessToken = createJwt({ sub: 'user@example.com' });
  const malformedAccessToken = 'invalid-token';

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
    vi.useFakeTimers();
    vi.setSystemTime(baseTime);

    router = {
      navigateByUrl: vi.fn().mockResolvedValue(true)
    };
    notificationService = {
      warning: vi.fn()
    };

    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        {
          provide: Router,
          useValue: router
        },
        {
          provide: I18nService,
          useValue: {
            t: (key: string) => key === 'auth.session.expired'
              ? 'Sessione scaduta, effettua nuovamente l accesso'
              : key
          }
        },
        {
          provide: NotificationService,
          useValue: notificationService
        }
      ]
    });

    httpTestingController = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTestingController.verify();
    sessionStorage.clear();
    vi.useRealTimers();
    TestBed.resetTestingModule();
  });

  it('reads the exp claim and detects valid, expired, malformed and exp-less tokens', () => {
    const authService = TestBed.inject(AuthService);

    expect(authService.getAccessTokenExpirationTimeMs(validAccessToken)).toBe(baseTime.getTime() + 300_000);
    expect(authService.isAccessTokenExpired(validAccessToken)).toBe(false);
    expect(authService.isAccessTokenExpired(expiredAccessToken)).toBe(true);
    expect(authService.getAccessTokenExpirationTimeMs(malformedAccessToken)).toBeNull();
    expect(authService.isAccessTokenExpired(malformedAccessToken)).toBe(true);
    expect(authService.getAccessTokenExpirationTimeMs(noExpAccessToken)).toBeNull();
    expect(authService.isAccessTokenExpired(noExpAccessToken)).toBe(true);
  });

  it('stores access token after authenticated login and schedules forced logout from exp', () => {
    const authService = TestBed.inject(AuthService);

    authService.login('user@example.com', 'Secret1!').subscribe((response) => {
      expect(response).toEqual(authenticatedLoginResponse(validAccessToken));
      expect(authService.getAccessToken()).toBe(validAccessToken);
      expect(authService.getPendingMfaChallenge()).toBeNull();
    });

    const request = httpTestingController.expectOne('/api/auth/login');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({
      email: 'user@example.com',
      password: 'Secret1!'
    });
    request.flush(authenticatedLoginResponse(validAccessToken));

    vi.advanceTimersByTime(299_999);
    expect(authService.getAccessToken()).toBe(validAccessToken);
    expect(notificationService.warning).not.toHaveBeenCalled();

    vi.advanceTimersByTime(1);
    expect(authService.getAccessToken()).toBeNull();
    expect(notificationService.warning).toHaveBeenCalledWith(
      'Sessione scaduta, effettua nuovamente l accesso',
      expect.objectContaining({ titleKey: 'alert.title.warning' })
    );
    expect(router.navigateByUrl).toHaveBeenCalledWith('/login');
  });

  it('restores the timer at bootstrap when a stored token is still valid', () => {
    sessionStorage.setItem('hrm.accessToken', validAccessToken);

    const authService = TestBed.inject(AuthService);

    expect(authService.getValidAccessToken()).toBe(validAccessToken);

    vi.advanceTimersByTime(300_000);
    expect(authService.getAccessToken()).toBeNull();
    expect(notificationService.warning).toHaveBeenCalledTimes(1);
    expect(router.navigateByUrl).toHaveBeenCalledWith('/login');
  });

  it('forces logout immediately at bootstrap when the stored token is expired', () => {
    sessionStorage.setItem('hrm.accessToken', expiredAccessToken);

    const authService = TestBed.inject(AuthService);

    expect(authService.getAccessToken()).toBeNull();
    expect(authService.hasToken()).toBe(false);
    expect(notificationService.warning).toHaveBeenCalledTimes(1);
    expect(router.navigateByUrl).toHaveBeenCalledWith('/login');
  });

  it('treats exp-less stored tokens as invalid at bootstrap', () => {
    sessionStorage.setItem('hrm.accessToken', noExpAccessToken);
    TestBed.inject(AuthService);

    expect(sessionStorage.getItem('hrm.accessToken')).toBeNull();
    expect(notificationService.warning).toHaveBeenCalledTimes(1);
  });

  it('treats malformed stored tokens as invalid at bootstrap', () => {
    sessionStorage.setItem('hrm.accessToken', malformedAccessToken);
    TestBed.inject(AuthService);

    expect(sessionStorage.getItem('hrm.accessToken')).toBeNull();
    expect(notificationService.warning).toHaveBeenCalledTimes(1);
  });

  it('does not store access token when login requires MFA', () => {
    const authService = TestBed.inject(AuthService);

    authService.login('user@example.com', 'Secret1!').subscribe((response) => {
      expect(response).toEqual(emailMfaChallengeResponse());
      expect(authService.getAccessToken()).toBeNull();
      expect(authService.getPendingMfaChallenge()).toEqual(emailMfaChallengeResponse().mfaChallenge);
    });

    const request = httpTestingController.expectOne('/api/auth/login');
    expect(request.request.method).toBe('POST');
    request.flush(emailMfaChallengeResponse());
  });

  it('stores access token after email OTP verification', () => {
    const authService = TestBed.inject(AuthService);

    authService.login('user@example.com', 'Secret1!').subscribe();
    httpTestingController.expectOne('/api/auth/login').flush(emailMfaChallengeResponse());

    authService.verifyEmailOtp('challenge-id', '123456', true).subscribe((response) => {
      expect(response).toEqual(authenticatedLoginResponse(validAccessToken));
      expect(authService.getAccessToken()).toBe(validAccessToken);
      expect(authService.getPendingMfaChallenge()).toBeNull();
    });

    const request = httpTestingController.expectOne('/api/auth/mfa/email/verify');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({
      challengeId: 'challenge-id',
      code: '123456',
      rememberDevice: true
    });
    request.flush(authenticatedLoginResponse(validAccessToken));
  });

  it('updates the in-memory MFA challenge after email resend', () => {
    const authService = TestBed.inject(AuthService);

    authService.login('user@example.com', 'Secret1!').subscribe();
    httpTestingController.expectOne('/api/auth/login').flush(emailMfaChallengeResponse());

    const resentChallengeResponse: MfaRequiredLoginResponse = {
      ...emailMfaChallengeResponse(),
      mfaChallenge: {
        ...emailMfaChallengeResponse().mfaChallenge,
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

  it('stores the selected MFA challenge after method selection', () => {
    const authService = TestBed.inject(AuthService);

    authService.login('user@example.com', 'Secret1!').subscribe();
    httpTestingController.expectOne('/api/auth/login').flush(mfaMethodSelectionResponse());

    authService.selectMfaMethod('selection-challenge-id', 'TOTP').subscribe((response) => {
      expect(response).toEqual(totpMfaChallengeResponse());
      expect(authService.getAccessToken()).toBeNull();
      expect(authService.getPendingMfaChallenge()).toEqual(totpMfaChallengeResponse().mfaChallenge);
    });

    const request = httpTestingController.expectOne('/api/auth/mfa/select');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({
      challengeId: 'selection-challenge-id',
      method: 'TOTP'
    });
    request.flush(totpMfaChallengeResponse());
  });

  it('loads authenticated user from me endpoint', () => {
    const authService = TestBed.inject(AuthService);
    sessionStorage.setItem('hrm.accessToken', validAccessToken);

    authService.me().subscribe((user) => {
      expect(user.email).toBe('user@example.com');
    });

    const request = httpTestingController.expectOne('/api/auth/me');
    expect(request.request.method).toBe('GET');
    request.flush(authenticatedLoginResponse(validAccessToken).user);
  });

  it('clears token and timer on manual logout without showing expiry feedback', () => {
    const authService = TestBed.inject(AuthService);

    authService.login('user@example.com', 'Secret1!').subscribe();
    httpTestingController.expectOne('/api/auth/login').flush(authenticatedLoginResponse(validAccessToken));

    authService.logout();
    vi.advanceTimersByTime(300_000);

    expect(authService.getAccessToken()).toBeNull();
    expect(notificationService.warning).not.toHaveBeenCalled();
  });

  it('clears pending MFA challenge on manual logout', () => {
    const authService = TestBed.inject(AuthService);

    authService.login('user@example.com', 'Secret1!').subscribe();
    httpTestingController.expectOne('/api/auth/login').flush(emailMfaChallengeResponse());

    authService.logout();

    expect(authService.getPendingMfaChallenge()).toBeNull();
  });

  it('keeps forced logout idempotent when triggered multiple times', () => {
    sessionStorage.setItem('hrm.accessToken', validAccessToken);
    const authService = TestBed.inject(AuthService);

    authService.forceLogoutForExpiredSession();
    authService.forceLogoutForExpiredSession();

    expect(notificationService.warning).toHaveBeenCalledTimes(1);
    expect(router.navigateByUrl).toHaveBeenCalledTimes(1);
  });

  it('requests current MFA status', () => {
    const authService = TestBed.inject(AuthService);

    authService.getMfaStatus().subscribe((response) => {
      expect(response).toEqual(mfaStatusResponse);
    });

    const request = httpTestingController.expectOne('/api/my/mfa');
    expect(request.request.method).toBe('GET');
    request.flush(mfaStatusResponse);
  });

  it('updates email OTP self-service state', () => {
    const authService = TestBed.inject(AuthService);

    authService.updateEmailOtp(true).subscribe((response) => {
      expect(response.emailOtpEnabled).toBe(true);
    });

    const request = httpTestingController.expectOne('/api/my/mfa/email-otp');
    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toEqual({ enabled: true });
    request.flush({ ...mfaStatusResponse, emailOtpEnabled: true, canDisableEmailOtp: true });
  });

  it('starts TOTP setup and confirms the code', () => {
    const authService = TestBed.inject(AuthService);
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
    const authService = TestBed.inject(AuthService);

    authService.revokeTrustedDevices().subscribe((response) => {
      expect(response.trustedDeviceCount).toBe(0);
    });

    const request = httpTestingController.expectOne('/api/my/mfa/trusted-devices');
    expect(request.request.method).toBe('DELETE');
    request.flush({ ...mfaStatusResponse, trustedDeviceCount: 0 });
  });

  it('requests password reset with generic payload', () => {
    const authService = TestBed.inject(AuthService);

    authService.requestPasswordReset('user@example.com').subscribe((response) => {
      expect(response.accepted).toBe(true);
    });

    const request = httpTestingController.expectOne('/api/auth/password-reset/request');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ email: 'user@example.com' });
    request.flush({ accepted: true });
  });

  it('validates and confirms password reset token', () => {
    const authService = TestBed.inject(AuthService);

    authService.validatePasswordResetToken('token-123').subscribe((response) => {
      expect(response.valid).toBe(true);
    });
    authService.confirmPasswordReset('token-123', 'ResetPass1!').subscribe((response) => {
      expect(response.completed).toBe(true);
    });

    const validateRequest = httpTestingController.expectOne('/api/auth/password-reset/validate');
    expect(validateRequest.request.method).toBe('POST');
    expect(validateRequest.request.body).toEqual({ token: 'token-123' });
    validateRequest.flush({ valid: true, expiresAt: '2026-05-21T10:30:00Z' });

    const confirmRequest = httpTestingController.expectOne('/api/auth/password-reset/confirm');
    expect(confirmRequest.request.method).toBe('POST');
    expect(confirmRequest.request.body).toEqual({ token: 'token-123', newPassword: 'ResetPass1!' });
    confirmRequest.flush({ completed: true });
  });

  it('calls backend logout without mutating local state by itself', () => {
    const authService = TestBed.inject(AuthService);

    authService.logoutRequest().subscribe();

    const request = httpTestingController.expectOne('/api/auth/logout');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({});
    request.flush(null);
  });
});

function authenticatedLoginResponse(accessToken: string): AuthenticatedLoginResponse {
  return {
    status: 'AUTHENTICATED',
    accessToken,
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
}

function emailMfaChallengeResponse(): MfaRequiredLoginResponse {
  return {
    status: 'MFA_REQUIRED',
    accessToken: null,
    tokenType: null,
    expiresIn: 0,
    user: null,
    mfaChallenge: {
      challengeId: 'challenge-id',
      method: 'EMAIL_OTP',
      availableMethods: [mfaMethodOption('EMAIL_OTP', 'u***@example.com')],
      expiresAt: '2026-05-20T09:30:00Z',
      resendAvailableAt: '2026-05-20T09:00:30Z',
      destinationMasked: 'u***@example.com'
    }
  };
}

function totpMfaChallengeResponse(): MfaRequiredLoginResponse {
  return {
    ...emailMfaChallengeResponse(),
    mfaChallenge: {
      challengeId: 'totp-challenge-id',
      method: 'TOTP',
      availableMethods: [mfaMethodOption('TOTP')],
      expiresAt: '2026-05-20T09:30:00Z',
      resendAvailableAt: null,
      destinationMasked: null
    }
  };
}

function mfaMethodSelectionResponse(): MfaRequiredLoginResponse {
  return {
    ...emailMfaChallengeResponse(),
    mfaChallenge: {
      challengeId: 'selection-challenge-id',
      method: null,
      availableMethods: [
        mfaMethodOption('EMAIL_OTP', 'u***@example.com'),
        mfaMethodOption('TOTP', null, true)
      ],
      expiresAt: '2026-05-20T09:30:00Z',
      resendAvailableAt: null,
      destinationMasked: null
    }
  };
}

function mfaMethodOption(method: MfaMethod, destinationMasked: string | null = null, recommended = false) {
  return {
    method,
    destinationMasked,
    recommended
  };
}

function createJwt(payload: Record<string, unknown>): string {
  return `${encodeSegment({ alg: 'HS256', typ: 'JWT' })}.${encodeSegment(payload)}.signature`;
}

function encodeSegment(value: Record<string, unknown>): string {
  return btoa(JSON.stringify(value))
    .replace(/\+/g, '-')
    .replace(/\//g, '_')
    .replace(/=+$/g, '');
}

function toUnixSeconds(date: Date): number {
  return Math.floor(date.getTime() / 1000);
}
