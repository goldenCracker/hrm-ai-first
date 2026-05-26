import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Router } from '@angular/router';
import { BehaviorSubject, Observable, of, tap, throwError } from 'rxjs';

import {
  AuthenticatedUser,
  LoginResponse,
  MfaChallenge,
  MfaMethod,
  PasswordResetConfirmResponse,
  PasswordChangeEmailOtpResponse,
  PasswordChangePayload,
  PasswordChangeResponse,
  PasswordResetRequestResponse,
  PasswordResetTokenValidationResponse,
  MfaStatusResponse,
  MfaTotpConfirmResponse,
  MfaTotpSetupResponse,
  isAuthenticatedLoginResponse,
  isMfaRequiredLoginResponse
} from './auth.models';
import { isJwtExpired, readJwtExpirationTimeMs } from './jwt-expiry.util';
import { I18nService } from '../i18n/i18n.service';
import { NotificationService } from '../../shared/feedback/notification.service';

const ACCESS_TOKEN_KEY = 'hrm.accessToken';
const SESSION_INVALID_ERROR = 'AUTH_SESSION_INVALID';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly currentUserSubject = new BehaviorSubject<AuthenticatedUser | null>(null);
  private readonly pendingMfaChallengeSubject = new BehaviorSubject<MfaChallenge | null>(null);
  private logoutTimerId: ReturnType<typeof setTimeout> | null = null;
  private forcedLogoutInProgress = false;
  private expiredSessionNotificationShown = false;

  readonly currentUser$ = this.currentUserSubject.asObservable();
  readonly pendingMfaChallenge$ = this.pendingMfaChallengeSubject.asObservable();

  constructor(
    private readonly http: HttpClient,
    private readonly router: Router,
    private readonly i18n: I18nService,
    private readonly notificationService: NotificationService
  ) {
    this.restoreSessionExpirationTimer();
  }

  login(email: string, password: string): Observable<LoginResponse> {
    return this.http.post<LoginResponse>('/api/auth/login', { email, password }).pipe(
      tap((response) => this.applyLoginResponse(response))
    );
  }

  me(): Observable<AuthenticatedUser> {
    return this.http.get<AuthenticatedUser>('/api/auth/me').pipe(
      tap((user) => this.currentUserSubject.next(user))
    );
  }

  loadAuthenticatedUser(): Observable<AuthenticatedUser> {
    if (!this.hasToken()) {
      return throwError(() => new Error(SESSION_INVALID_ERROR));
    }

    const currentUser = this.currentUserSubject.value;
    if (currentUser) {
      return of(currentUser);
    }
    return this.me();
  }

  verifyEmailOtp(challengeId: string, code: string, rememberDevice = false): Observable<LoginResponse> {
    return this.http.post<LoginResponse>('/api/auth/mfa/email/verify', { challengeId, code, rememberDevice }).pipe(
      tap((response) => this.applyLoginResponse(response))
    );
  }

  verifyTotp(challengeId: string, code: string, rememberDevice = false): Observable<LoginResponse> {
    return this.http.post<LoginResponse>('/api/auth/mfa/totp/verify', { challengeId, code, rememberDevice }).pipe(
      tap((response) => this.applyLoginResponse(response))
    );
  }

  resendEmailOtp(challengeId: string): Observable<LoginResponse> {
    return this.http.post<LoginResponse>('/api/auth/mfa/email/resend', { challengeId }).pipe(
      tap((response) => this.applyLoginResponse(response))
    );
  }

  selectMfaMethod(challengeId: string, method: MfaMethod): Observable<LoginResponse> {
    return this.http.post<LoginResponse>('/api/auth/mfa/select', { challengeId, method }).pipe(
      tap((response) => this.applyLoginResponse(response))
    );
  }

  requestPasswordReset(email: string): Observable<PasswordResetRequestResponse> {
    return this.http.post<PasswordResetRequestResponse>('/api/auth/password-reset/request', { email });
  }

  validatePasswordResetToken(token: string): Observable<PasswordResetTokenValidationResponse> {
    return this.http.post<PasswordResetTokenValidationResponse>('/api/auth/password-reset/validate', { token });
  }

  confirmPasswordReset(token: string, newPassword: string): Observable<PasswordResetConfirmResponse> {
    return this.http.post<PasswordResetConfirmResponse>('/api/auth/password-reset/confirm', { token, newPassword });
  }

  requestPasswordChangeEmailOtp(): Observable<PasswordChangeEmailOtpResponse> {
    return this.http.post<PasswordChangeEmailOtpResponse>('/api/my/password/email-otp', {});
  }

  changePassword(payload: PasswordChangePayload): Observable<PasswordChangeResponse> {
    return this.http.put<PasswordChangeResponse>('/api/my/password', payload);
  }

  logoutRequest(): Observable<void> {
    return this.http.post<void>('/api/auth/logout', {});
  }

  getMfaStatus(): Observable<MfaStatusResponse> {
    return this.http.get<MfaStatusResponse>('/api/my/mfa');
  }

  updateEmailOtp(enabled: boolean): Observable<MfaStatusResponse> {
    return this.http.put<MfaStatusResponse>('/api/my/mfa/email-otp', { enabled });
  }

  startTotpSetup(): Observable<MfaTotpSetupResponse> {
    return this.http.post<MfaTotpSetupResponse>('/api/my/mfa/totp/setup', {});
  }

  confirmTotpSetup(code: string): Observable<MfaTotpConfirmResponse> {
    return this.http.post<MfaTotpConfirmResponse>('/api/my/mfa/totp/confirm', { code });
  }

  disableTotp(): Observable<MfaStatusResponse> {
    return this.http.delete<MfaStatusResponse>('/api/my/mfa/totp');
  }

  revokeTrustedDevices(): Observable<MfaStatusResponse> {
    return this.http.delete<MfaStatusResponse>('/api/my/mfa/trusted-devices');
  }

  logout(): void {
    this.resetForcedLogoutState();
    this.clearAuthenticatedSession();
    this.clearMfaChallenge();
  }

  getAccessToken(): string | null {
    return sessionStorage.getItem(ACCESS_TOKEN_KEY);
  }

  getValidAccessToken(): string | null {
    const token = this.getAccessToken();
    return this.isAccessTokenExpired(token) ? null : token;
  }

  hasToken(): boolean {
    return this.getValidAccessToken() !== null;
  }

  getAccessTokenExpirationTimeMs(token: string | null = this.getAccessToken()): number | null {
    return readJwtExpirationTimeMs(token);
  }

  isAccessTokenExpired(token: string | null = this.getAccessToken()): boolean {
    return isJwtExpired(token);
  }

  forceLogoutForExpiredSession(): void {
    if (this.forcedLogoutInProgress) {
      return;
    }

    this.forcedLogoutInProgress = true;
    this.clearAuthenticatedSession();
    this.clearMfaChallenge();

    if (!this.expiredSessionNotificationShown) {
      this.expiredSessionNotificationShown = true;
      this.notificationService.warning(this.i18n.t('auth.session.expired'), {
        titleKey: 'alert.title.warning',
        dismissible: true
      });
    }

    void this.router.navigateByUrl('/login');
  }

  getPendingMfaChallenge(): MfaChallenge | null {
    return this.pendingMfaChallengeSubject.value;
  }

  clearMfaChallenge(): void {
    this.pendingMfaChallengeSubject.next(null);
  }

  private applyLoginResponse(response: LoginResponse): void {
    if (isAuthenticatedLoginResponse(response)) {
      this.resetForcedLogoutState();
      this.pendingMfaChallengeSubject.next(null);
      this.setAccessToken(response.accessToken);
      this.currentUserSubject.next(response.user);
      this.scheduleTokenExpiration(response.accessToken);
      return;
    }

    if (isMfaRequiredLoginResponse(response)) {
      this.clearAuthenticatedSession();
      this.pendingMfaChallengeSubject.next(response.mfaChallenge);
    }
  }

  private clearAuthenticatedSession(): void {
    this.clearLogoutTimer();
    sessionStorage.removeItem(ACCESS_TOKEN_KEY);
    this.currentUserSubject.next(null);
  }

  private setAccessToken(token: string): void {
    sessionStorage.setItem(ACCESS_TOKEN_KEY, token);
  }

  private restoreSessionExpirationTimer(): void {
    const token = this.getAccessToken();
    if (!token) {
      return;
    }

    if (this.isAccessTokenExpired(token)) {
      this.forceLogoutForExpiredSession();
      return;
    }

    this.scheduleTokenExpiration(token);
  }

  private scheduleTokenExpiration(token: string): void {
    this.clearLogoutTimer();

    const expirationTimeMs = this.getAccessTokenExpirationTimeMs(token);
    if (expirationTimeMs === null) {
      this.forceLogoutForExpiredSession();
      return;
    }

    const timeoutMs = expirationTimeMs - Date.now();
    if (timeoutMs <= 0) {
      this.forceLogoutForExpiredSession();
      return;
    }

    this.logoutTimerId = setTimeout(() => {
      this.logoutTimerId = null;
      this.forceLogoutForExpiredSession();
    }, timeoutMs);
  }

  private clearLogoutTimer(): void {
    if (this.logoutTimerId === null) {
      return;
    }

    clearTimeout(this.logoutTimerId);
    this.logoutTimerId = null;
  }

  private resetForcedLogoutState(): void {
    this.forcedLogoutInProgress = false;
    this.expiredSessionNotificationShown = false;
  }
}
