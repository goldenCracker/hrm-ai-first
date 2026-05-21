import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable, of, tap } from 'rxjs';

import {
  AuthenticatedUser,
  LoginResponse,
  MfaChallenge,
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

  verifyEmailOtp(challengeId: string, code: string): Observable<LoginResponse> {
    return this.http.post<LoginResponse>('/api/auth/mfa/email/verify', { challengeId, code }).pipe(
      tap((response) => this.applyLoginResponse(response))
    );
  }

  verifyTotp(challengeId: string, code: string): Observable<LoginResponse> {
    return this.http.post<LoginResponse>('/api/auth/mfa/totp/verify', { challengeId, code }).pipe(
      tap((response) => this.applyLoginResponse(response))
    );
  }

  resendEmailOtp(challengeId: string): Observable<LoginResponse> {
    return this.http.post<LoginResponse>('/api/auth/mfa/email/resend', { challengeId }).pipe(
      tap((response) => this.applyLoginResponse(response))
    );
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
