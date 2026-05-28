import { NgClass } from '@angular/common';
import { Component, computed, inject, OnDestroy, OnInit, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';

import {
  LoginResponse,
  MfaChallenge,
  MfaMethod,
  MfaMethodOption,
  isAuthenticatedLoginResponse,
  isMfaRequiredLoginResponse
} from '../../core/auth/auth.models';
import { AuthService } from '../../core/auth/auth.service';
import { I18nKey } from '../../core/i18n/i18n.messages';
import { LanguageCode } from '../../core/i18n/i18n.models';
import { I18nService } from '../../core/i18n/i18n.service';
import { AppCheckboxComponent } from '../../shared/components/checkbox/app-checkbox.component';
import { EmailFieldComponent } from '../../shared/form-fields/email-field.component';
import { PasswordFieldComponent } from '../../shared/form-fields/password-field.component';
import { NotificationService } from '../../shared/feedback/notification.service';
import { MfaTimerPipe } from './mfa-timer.pipe';

type MfaErrorContext = 'select' | 'verify' | 'resend';
type NotificationKind = 'danger' | 'warning';
type OtpFieldState = 'default' | 'error' | 'success';
type LoginPhase = 'credentials' | 'picker' | 'code';

@Component({
  selector: 'app-login',
  imports: [
    NgClass,
    ReactiveFormsModule,
    RouterLink,
    AppCheckboxComponent,
    EmailFieldComponent,
    PasswordFieldComponent,
    MfaTimerPipe
  ],
  templateUrl: './login.component.html',
  styleUrl: './login.component.scss'
})
export class LoginComponent implements OnInit, OnDestroy {
  private static readonly resendDurationSeconds = 60;
  private static readonly codeExpiryDurationSeconds = 600;
  private static readonly countdownCircumferenceValue = 69.1;
  private static readonly accountInactiveCode = 'AUTH_ACCOUNT_INACTIVE';
  private static readonly accountLockedCode = 'AUTH_ACCOUNT_LOCKED';
  private static readonly mfaSetupRequiredCode = 'AUTH_MFA_SETUP_REQUIRED';
  private static readonly mfaInvalidCode = 'AUTH_MFA_INVALID';
  private static readonly mfaNotAvailableCode = 'AUTH_MFA_NOT_AVAILABLE';
  private static readonly genericMfaFailureMessage = 'Unable to complete MFA verification';
  private static readonly invalidMfaMessage = 'Invalid MFA challenge or code';
  private static readonly challengeNotPendingMessage = 'MFA challenge is not pending';
  private static readonly challengeNoLongerValidMessage = 'MFA challenge is no longer valid';
  private static readonly resendNotAvailableMessage = 'MFA resend is not available yet';
  private static readonly resendLimitReachedMessage = 'MFA resend limit reached';
  private static readonly resendUnsupportedMessage = 'MFA challenge does not support email resend';

  private readonly authService = inject(AuthService);
  private readonly formBuilder = inject(NonNullableFormBuilder);
  private readonly router = inject(Router);
  private readonly notificationService = inject(NotificationService);
  protected readonly i18n = inject(I18nService);

  private timerActivationTimeout: number | null = null;
  private resendCountdownInterval: number | null = null;
  private codeExpiryInterval: number | null = null;

  protected readonly loginForm = this.formBuilder.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required]]
  });

  protected readonly mfaForm = this.formBuilder.group({
    code: ['', [Validators.required, Validators.pattern(/^\d{6}$/)]],
    rememberDevice: false
  });

  protected submitted = false;
  protected mfaSubmitted = false;
  protected readonly loginLoading = signal(false);
  protected readonly selectMethodLoading = signal(false);
  protected readonly verifyLoading = signal(false);
  protected readonly resendLoading = signal(false);
  protected readonly resendCountdown = signal(LoginComponent.resendDurationSeconds);
  protected readonly codeExpiry = signal(LoginComponent.codeExpiryDurationSeconds);
  protected readonly mfaChallenge = signal<MfaChallenge | null>(this.authService.getPendingMfaChallenge());
  protected readonly selectedMfaMethod = signal<MfaMethod | null>(null);
  protected readonly availableMfaMethods = computed(() => this.mfaChallenge()?.availableMethods ?? []);
  protected readonly currentPhase = computed<LoginPhase>(() => {
    const challenge = this.mfaChallenge();
    if (!challenge) {
      return 'credentials';
    }
    return this.shouldShowMethodPicker(challenge) ? 'picker' : 'code';
  });
  protected readonly mfaStepActive = computed(() => this.currentPhase() !== 'credentials');
  protected readonly methodPickerActive = computed(() => this.currentPhase() === 'picker');
  protected readonly mfaCodeStepActive = computed(() => this.currentPhase() === 'code');
  protected readonly countdownCircumference = LoginComponent.countdownCircumferenceValue;
  protected readonly otpFieldState = signal<OtpFieldState>('default');
  protected readonly mfaInlineErrorKey = signal<I18nKey | null>(null);
  protected readonly otpPlaceholder = '- - - - - -';
  protected readonly languageOptions: ReadonlyArray<{ readonly code: LanguageCode; readonly label: string }> = [
    { code: 'it', label: 'Italiano' },
    { code: 'fr', label: 'Francais' },
    { code: 'en', label: 'English' }
  ];

  ngOnInit(): void {
    this.syncChallengeState(this.mfaChallenge());
  }

  ngOnDestroy(): void {
    this.clearMfaTimers();
  }

  protected updateLanguage(event: Event): void {
    const select = event.target as HTMLSelectElement;
    this.i18n.setLanguage(select.value as LanguageCode);
  }

  protected submitLogin(): void {
    this.submitted = true;
    const email = this.loginForm.controls.email.value.trim().toLowerCase();
    const password = this.loginForm.controls.password.value;
    this.loginForm.controls.email.setValue(email);

    if (password.trim().length === 0) {
      this.loginForm.controls.password.setErrors({ required: true });
    }

    if (this.loginForm.invalid) {
      this.loginForm.markAllAsTouched();
      return;
    }

    this.loginLoading.set(true);
    this.authService.login(email, password)
      .pipe(finalize(() => this.loginLoading.set(false)))
      .subscribe({
        next: (response) => this.handleLoginResponse(response),
        error: (error) =>
          this.notificationService.error(this.i18n.t(this.resolveErrorMessageKey(error)), {
            titleKey: 'alert.title.danger',
            dismissible: true
          })
      });
  }

  protected submitMfaCode(): void {
    const challenge = this.mfaChallenge();
    if (!challenge) {
      this.backToLogin();
      return;
    }
    if (this.isCurrentChallengeExpired()) {
      return;
    }

    this.mfaSubmitted = true;
    const code = this.normalizeOtpCode(this.mfaForm.controls.code.value);
    this.mfaForm.controls.code.setValue(code);

    if (this.mfaForm.invalid) {
      this.applyInlineMfaError('auth.mfa.errors.codeLength');
      this.mfaForm.markAllAsTouched();
      return;
    }

    this.clearInlineMfaFeedback();
    this.verifyLoading.set(true);
    this.resolveVerifyRequest(challenge, code)
      .pipe(finalize(() => this.verifyLoading.set(false)))
      .subscribe({
        next: (response) => {
          this.otpFieldState.set('success');
          this.handleLoginResponse(response);
        },
        error: (error) => this.handleMfaError(error, 'verify')
      });
  }

  protected selectMfaMethod(method: MfaMethod): void {
    if (this.selectMethodLoading()) {
      return;
    }
    this.selectedMfaMethod.set(method);
  }

  protected submitMfaMethodSelection(): void {
    const challenge = this.mfaChallenge();
    const method = this.selectedMfaMethod();
    if (!challenge || !this.methodPickerActive() || method === null) {
      return;
    }

    this.clearInlineMfaFeedback();
    this.selectMethodLoading.set(true);
    this.authService.selectMfaMethod(challenge.challengeId, method)
      .pipe(finalize(() => this.selectMethodLoading.set(false)))
      .subscribe({
        next: (response) => this.handleLoginResponse(response),
        error: (error) => this.handleMfaError(error, 'select')
      });
  }

  protected resendEmailCode(): void {
    const challenge = this.mfaChallenge();
    if (!challenge || challenge.method !== 'EMAIL_OTP' || this.resendCountdown() > 0 || this.isCurrentChallengeExpired()) {
      return;
    }

    this.clearInlineMfaFeedback();
    this.resendCountdown.set(LoginComponent.resendDurationSeconds);
    this.startResendCountdown();
    this.resendLoading.set(true);
    this.authService.resendEmailOtp(challenge.challengeId)
      .pipe(finalize(() => this.resendLoading.set(false)))
      .subscribe({
        next: (response) => {
          this.codeExpiry.set(LoginComponent.codeExpiryDurationSeconds);
          this.handleLoginResponse(response);
          this.notificationService.success(this.i18n.t('auth.mfa.messages.emailResent'), {
            titleKey: 'alert.title.success',
            dismissible: true
          });
        },
        error: (error) => this.handleMfaError(error, 'resend')
      });
  }

  protected backToLogin(): void {
    this.authService.clearMfaChallenge();
    this.mfaChallenge.set(null);
    this.selectedMfaMethod.set(null);
    this.mfaSubmitted = false;
    this.mfaForm.reset();
    this.clearInlineMfaFeedback();
    this.clearMfaTimers();
    this.resendCountdown.set(LoginComponent.resendDurationSeconds);
    this.codeExpiry.set(LoginComponent.codeExpiryDurationSeconds);
    this.loginForm.controls.password.setValue('');
    this.loginForm.controls.password.markAsPristine();
    this.loginForm.controls.password.markAsUntouched();
  }

  protected handleOtpInput(event: Event): void {
    const input = event.target as HTMLInputElement;
    const sanitizedValue = this.normalizeOtpCode(input.value);
    if (input.value !== sanitizedValue) {
      input.value = sanitizedValue;
    }
    this.mfaForm.controls.code.setValue(sanitizedValue);

    if (this.mfaInlineErrorKey() || this.otpFieldState() !== 'default') {
      this.clearInlineMfaFeedback();
    }
  }

  protected currentTitle(): string {
    return this.i18n.t(
      this.currentPhase() === 'picker'
        ? 'auth.mfa.picker.title'
        : this.currentPhase() === 'code'
          ? 'auth.mfa.title'
          : 'login.title'
    );
  }

  protected currentSubtitle(): string {
    return this.i18n.t(
      this.currentPhase() === 'picker'
        ? 'auth.mfa.picker.subtitle'
        : this.currentPhase() === 'code'
          ? 'auth.mfa.subtitle'
          : 'login.subtitle'
    );
  }

  protected currentMfaMethodLabel(): string {
    const method = this.mfaChallenge()?.method;
    if (!method) {
      return '';
    }
    return this.i18n.t(this.resolveMethodMessageKey(method));
  }

  protected currentMfaDestinationMessage(): string {
    const destinationMasked = this.mfaChallenge()?.destinationMasked;
    if (!destinationMasked) {
      return '';
    }
    return this.i18n.t('auth.mfa.messages.codeSentTo', { destination: destinationMasked });
  }

  protected showEmailResend(): boolean {
    return this.mfaCodeStepActive() && this.mfaChallenge()?.method === 'EMAIL_OTP';
  }

  protected showResendCountdown(): boolean {
    return this.showEmailResend() && this.resendCountdown() > 0;
  }

  protected resendCountdownOffset(): number {
    return this.countdownCircumference * (1 - this.resendCountdown() / LoginComponent.resendDurationSeconds);
  }

  protected currentInlineMfaError(): string {
    return this.mfaInlineErrorKey() ? this.i18n.t(this.mfaInlineErrorKey()!) : '';
  }

  protected showExpiredCodeMessage(): boolean {
    return this.isCurrentChallengeExpired();
  }

  protected isOtpSubmitDisabled(): boolean {
    return this.verifyLoading() || this.resendLoading() || this.isCurrentChallengeExpired();
  }

  protected isResendDisabled(): boolean {
    return this.verifyLoading() || this.resendLoading() || this.resendCountdown() > 0 || this.isCurrentChallengeExpired();
  }

  protected otpFieldClasses(): Record<string, boolean> {
    return {
      'otp-default': this.otpFieldState() === 'default',
      'otp-error': this.otpFieldState() === 'error',
      'otp-success': this.otpFieldState() === 'success'
    };
  }

  protected isMethodSelected(method: MfaMethod): boolean {
    return this.selectedMfaMethod() === method;
  }

  protected currentPickerMethodDescription(option: MfaMethodOption): string {
    if (option.method === 'EMAIL_OTP') {
      return this.i18n.t('auth.mfa.picker.emailDescription', {
        destination: option.destinationMasked ?? '***'
      });
    }
    return this.i18n.t('auth.mfa.picker.totpDescription');
  }

  private activateMfaTimers(challenge: MfaChallenge | null): void {
    this.clearMfaTimers();
    this.resendCountdown.set(this.resolveInitialResendCountdown(challenge));
    this.codeExpiry.set(this.resolveInitialCodeExpiry(challenge));
    this.timerActivationTimeout = window.setTimeout(() => {
      this.timerActivationTimeout = null;
      if (!this.mfaChallenge()) {
        return;
      }
      if (this.showEmailResend()) {
        this.startResendCountdown();
      }
      this.startCodeExpiryCountdown();
    }, 0);
  }

  private startResendCountdown(): void {
    this.clearResendCountdownInterval();
    if (this.resendCountdown() <= 0) {
      return;
    }

    this.resendCountdownInterval = window.setInterval(() => {
      const nextValue = this.resendCountdown() - 1;
      if (nextValue <= 0) {
        this.resendCountdown.set(0);
        this.clearResendCountdownInterval();
        return;
      }
      this.resendCountdown.set(nextValue);
    }, 1000);
  }

  private startCodeExpiryCountdown(): void {
    this.clearCodeExpiryInterval();
    if (this.codeExpiry() <= 0) {
      return;
    }

    this.codeExpiryInterval = window.setInterval(() => {
      const nextValue = this.codeExpiry() - 1;
      if (nextValue <= 0) {
        this.codeExpiry.set(0);
        this.clearCodeExpiryInterval();
        return;
      }
      this.codeExpiry.set(nextValue);
    }, 1000);
  }

  private clearMfaTimers(): void {
    if (this.timerActivationTimeout !== null) {
      window.clearTimeout(this.timerActivationTimeout);
      this.timerActivationTimeout = null;
    }
    this.clearResendCountdownInterval();
    this.clearCodeExpiryInterval();
  }

  private clearResendCountdownInterval(): void {
    if (this.resendCountdownInterval !== null) {
      window.clearInterval(this.resendCountdownInterval);
      this.resendCountdownInterval = null;
    }
  }

  private clearCodeExpiryInterval(): void {
    if (this.codeExpiryInterval !== null) {
      window.clearInterval(this.codeExpiryInterval);
      this.codeExpiryInterval = null;
    }
  }

  private handleLoginResponse(response: LoginResponse): void {
    if (isAuthenticatedLoginResponse(response)) {
      this.authService.clearMfaChallenge();
      this.mfaChallenge.set(null);
      this.selectedMfaMethod.set(null);
      this.mfaSubmitted = false;
      this.mfaForm.reset();
      this.clearMfaTimers();
      void this.router.navigateByUrl('/');
      return;
    }

    if (isMfaRequiredLoginResponse(response)) {
      this.mfaChallenge.set(response.mfaChallenge);
      this.mfaSubmitted = false;
      this.mfaForm.reset();
      this.clearInlineMfaFeedback();
      this.syncChallengeState(response.mfaChallenge);
    }
  }

  private resolveVerifyRequest(challenge: MfaChallenge, code: string) {
    const rememberDevice = this.mfaForm.controls.rememberDevice.getRawValue();
    if (!challenge.method) {
      throw new Error('MFA method is not selected');
    }
    return challenge.method === 'EMAIL_OTP'
      ? this.authService.verifyEmailOtp(challenge.challengeId, code, rememberDevice)
      : this.authService.verifyTotp(challenge.challengeId, code, rememberDevice);
  }

  private handleMfaError(error: unknown, context: MfaErrorContext): void {
    const resolvedError = this.resolveMfaError(error, context);

    if (resolvedError.inline) {
      this.applyInlineMfaError(resolvedError.key);
    } else {
      this.showNotification(resolvedError.key, resolvedError.kind);
    }

    if (resolvedError.blocking) {
      this.backToLogin();
    }
  }

  private resolveMfaError(
    error: unknown,
    context: MfaErrorContext
  ): { key: I18nKey; kind: NotificationKind; blocking: boolean; inline: boolean } {
    const code = this.readApiErrorCode(error);
    const message = this.readApiErrorMessage(error);

    if (code === LoginComponent.mfaNotAvailableCode || message === LoginComponent.resendUnsupportedMessage) {
      return { key: 'auth.mfa.errors.methodUnavailable', kind: 'danger', blocking: true, inline: false };
    }

    if (context === 'select') {
      return { key: 'auth.mfa.errors.expired', kind: 'danger', blocking: true, inline: false };
    }

    if (message === LoginComponent.resendNotAvailableMessage) {
      return { key: 'auth.mfa.errors.resendNotAvailable', kind: 'warning', blocking: false, inline: false };
    }

    if (message === LoginComponent.resendLimitReachedMessage) {
      return { key: 'auth.mfa.errors.attemptsExceeded', kind: 'danger', blocking: false, inline: false };
    }

    if (message === LoginComponent.challengeNoLongerValidMessage) {
      return { key: 'auth.mfa.errors.expiredSignInAgain', kind: 'danger', blocking: true, inline: false };
    }

    if (
      code === LoginComponent.mfaInvalidCode
      || message === LoginComponent.invalidMfaMessage
      || message === LoginComponent.genericMfaFailureMessage
    ) {
      return { key: 'auth.mfa.errors.invalidCodeRetry', kind: 'danger', blocking: false, inline: true };
    }

    if (message === LoginComponent.challengeNotPendingMessage) {
      return {
        key: this.isCurrentChallengeExpired() || context === 'resend'
          ? 'auth.mfa.errors.expiredSignInAgain'
          : 'auth.mfa.errors.attemptsExceeded',
        kind: 'danger',
        blocking: true,
        inline: false
      };
    }

    return { key: 'auth.mfa.errors.generic', kind: 'danger', blocking: false, inline: false };
  }

  private showNotification(key: I18nKey, kind: NotificationKind): void {
    const message = this.i18n.t(key);
    const options = {
      titleKey: kind === 'warning' ? 'alert.title.warning' : 'alert.title.danger',
      dismissible: true
    } as const;

    if (kind === 'warning') {
      this.notificationService.warning(message, options);
      return;
    }

    this.notificationService.error(message, options);
  }

  private resolveErrorMessageKey(error: unknown): I18nKey {
    const code = this.readApiErrorCode(error);
    if (code === LoginComponent.accountInactiveCode) {
      return 'login.errorAccountInactive';
    }
    if (code === LoginComponent.accountLockedCode) {
      return 'login.errorAccountLocked';
    }
    if (code === LoginComponent.mfaSetupRequiredCode) {
      return 'login.errorMfaSetupRequired';
    }
    return 'login.errorInvalidCredentials';
  }

  private resolveMethodMessageKey(method: MfaMethod): I18nKey {
    return method === 'EMAIL_OTP' ? 'auth.mfa.methods.emailOtp' : 'auth.mfa.methods.totp';
  }

  private syncChallengeState(challenge: MfaChallenge | null): void {
    this.clearMfaTimers();
    this.selectedMfaMethod.set(this.resolveDefaultMfaMethod(challenge));

    if (!challenge || this.shouldShowMethodPicker(challenge)) {
      return;
    }

    this.activateMfaTimers(challenge);
  }

  private shouldShowMethodPicker(challenge: MfaChallenge): boolean {
    return challenge.method === null && challenge.availableMethods.length > 1;
  }

  private resolveDefaultMfaMethod(challenge: MfaChallenge | null): MfaMethod | null {
    if (!challenge) {
      return null;
    }
    if (challenge.method) {
      return challenge.method;
    }
    return challenge.availableMethods[0]?.method ?? null;
  }

  private resolveInitialResendCountdown(challenge: MfaChallenge | null): number {
    const resendAvailableAt = challenge?.resendAvailableAt;
    if (!resendAvailableAt) {
      return LoginComponent.resendDurationSeconds;
    }

    const availableAtMs = Date.parse(resendAvailableAt);
    if (!Number.isFinite(availableAtMs)) {
      return LoginComponent.resendDurationSeconds;
    }

    const remainingSeconds = Math.ceil((availableAtMs - Date.now()) / 1000);
    return Math.max(0, Math.min(LoginComponent.resendDurationSeconds, remainingSeconds));
  }

  private resolveInitialCodeExpiry(challenge: MfaChallenge | null): number {
    const expiresAt = challenge?.expiresAt;
    if (!expiresAt) {
      return LoginComponent.codeExpiryDurationSeconds;
    }

    const expiresAtMs = Date.parse(expiresAt);
    if (!Number.isFinite(expiresAtMs)) {
      return LoginComponent.codeExpiryDurationSeconds;
    }

    const remainingSeconds = Math.ceil((expiresAtMs - Date.now()) / 1000);
    return Math.max(0, Math.min(LoginComponent.codeExpiryDurationSeconds, remainingSeconds));
  }

  private applyInlineMfaError(key: I18nKey): void {
    this.mfaInlineErrorKey.set(key);
    this.otpFieldState.set('error');
  }

  private clearInlineMfaFeedback(): void {
    this.mfaInlineErrorKey.set(null);
    this.otpFieldState.set('default');
  }

  private isCurrentChallengeExpired(): boolean {
    const expiresAt = this.mfaChallenge()?.expiresAt;
    if (!expiresAt) {
      return false;
    }

    const expiresAtMs = Date.parse(expiresAt);
    return Number.isFinite(expiresAtMs) && expiresAtMs <= Date.now();
  }

  private normalizeOtpCode(value: string): string {
    return value.replace(/\D/g, '').slice(0, 6);
  }

  private readApiErrorCode(error: unknown): string | null {
    if (typeof error !== 'object' || error === null || !('error' in error)) {
      return null;
    }
    const apiError = (error as { error?: { code?: unknown } }).error;
    return typeof apiError?.code === 'string' ? apiError.code : null;
  }

  private readApiErrorMessage(error: unknown): string | null {
    if (typeof error !== 'object' || error === null || !('error' in error)) {
      return null;
    }
    const apiError = (error as { error?: { message?: unknown } }).error;
    return typeof apiError?.message === 'string' ? apiError.message : null;
  }
}
