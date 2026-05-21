import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable, of, tap } from 'rxjs';

import {
  AuthenticatedUser,
  LoginResponse,
  MfaChallenge,
  MfaStatusResponse,
  MfaTotpConfirmResponse,
  MfaTotpSetupResponse,
  isAuthenticatedLoginResponse,
  isMfaRequiredLoginResponse
} from './auth.models';

const ACCESS_TOKEN_KEY = 'hrm.accessToken';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly currentUserSubject = new BehaviorSubject<AuthenticatedUser | null>(null);
  private readonly pendingMfaChallengeSubject = new BehaviorSubject<MfaChallenge | null>(null);

  readonly currentUser$ = this.currentUserSubject.asObservable();
  readonly pendingMfaChallenge$ = this.pendingMfaChallengeSubject.asObservable();

  constructor(private readonly http: HttpClient) {}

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
    this.clearAuthenticatedSession();
    this.clearMfaChallenge();
  }

  getAccessToken(): string | null {
    return sessionStorage.getItem(ACCESS_TOKEN_KEY);
  }

  hasToken(): boolean {
    return this.getAccessToken() !== null;
  }

  getPendingMfaChallenge(): MfaChallenge | null {
    return this.pendingMfaChallengeSubject.value;
  }

  clearMfaChallenge(): void {
    this.pendingMfaChallengeSubject.next(null);
  }

  private applyLoginResponse(response: LoginResponse): void {
    if (isAuthenticatedLoginResponse(response)) {
      this.pendingMfaChallengeSubject.next(null);
      this.setAccessToken(response.accessToken);
      this.currentUserSubject.next(response.user);
      return;
    }

    if (isMfaRequiredLoginResponse(response)) {
      this.clearAuthenticatedSession();
      this.pendingMfaChallengeSubject.next(response.mfaChallenge);
    }
  }

  private clearAuthenticatedSession(): void {
    sessionStorage.removeItem(ACCESS_TOKEN_KEY);
    this.currentUserSubject.next(null);
  }

  private setAccessToken(token: string): void {
    sessionStorage.setItem(ACCESS_TOKEN_KEY, token);
  }
}
