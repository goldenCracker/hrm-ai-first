import { Component, OnDestroy, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import * as QRCode from 'qrcode';

import {
  MfaMethod,
  MfaStatusResponse,
  MfaTotpSetupResponse,
  PasswordChangeEmailOtpResponse
} from '../../core/auth/auth.models';
import { AuthService } from '../../core/auth/auth.service';
import { resolveApiErrorMessage } from '../../core/i18n/api-error-message.util';
import { I18nKey } from '../../core/i18n/i18n.messages';
import { I18nService } from '../../core/i18n/i18n.service';
import { AppButtonComponent } from '../../shared/components/button/app-button.component';
import { AppDetailContentComponent } from '../../shared/components/detail-content/detail-content.component';
import { NotificationService } from '../../shared/feedback/notification.service';
import { PasswordFieldComponent } from '../../shared/form-fields/password-field.component';

@Component({
  selector: 'app-my-security',
  imports: [
    ReactiveFormsModule,
    AppButtonComponent,
    AppDetailContentComponent,
    PasswordFieldComponent
  ],
  templateUrl: './my-security.component.html',
  styleUrl: './my-security.component.scss'
})
export class MySecurityComponent implements OnDestroy {
  private static readonly passwordChangeEmailOtpResendSeconds = 60;

  private readonly authService = inject(AuthService);
  private readonly formBuilder = inject(NonNullableFormBuilder);
  private readonly notificationService = inject(NotificationService);
  protected readonly i18n = inject(I18nService);
  private passwordChangeEmailOtpCountdownInterval: number | null = null;

  protected readonly loading = signal(true);
  protected readonly loadError = signal(false);
  protected readonly emailOtpSaving = signal(false);
  protected readonly totpSetupLoading = signal(false);
  protected readonly totpConfirming = signal(false);
  protected readonly totpDisabling = signal(false);
  protected readonly trustedDevicesSaving = signal(false);
  protected readonly passwordChangeOtpSending = signal(false);
  protected readonly passwordChangeSaving = signal(false);
  protected readonly passwordChangeSubmitted = signal(false);
  protected readonly passwordChangeEmailOtpCountdown = signal(0);
  protected readonly selectedPasswordChangeMethod = signal<MfaMethod | null>(null);
  protected readonly passwordChangeEmailChallenge = signal<PasswordChangeEmailOtpResponse | null>(null);
  protected readonly totpQrCodeDataUrl = signal<string | null>(null);
  protected readonly totpQrCodeLoading = signal(false);
  protected readonly totpQrCodeError = signal(false);
  protected readonly showManualTotpKey = signal(false);
  protected readonly status = signal<MfaStatusResponse | null>(null);
  protected readonly pendingTotpSetup = signal<MfaTotpSetupResponse | null>(null);
  protected readonly totpConfirmForm = this.formBuilder.group({
    code: ['', [Validators.required, Validators.pattern(/^\d{6}$/)]]
  });
  protected readonly passwordChangeForm = this.formBuilder.group({
    currentPassword: ['', [Validators.required]],
    newPassword: ['', [Validators.required]],
    confirmNewPassword: ['', [Validators.required]],
    otpCode: ['', [Validators.required, Validators.pattern(/^\d{6}$/)]]
  });

  constructor() {
    this.loadStatus();
  }

  ngOnDestroy(): void {
    this.clearPasswordChangeEmailOtpCountdown();
  }

  protected retry(): void {
    this.loadStatus();
  }

  protected currentMfaState(): string {
    return this.i18n.t(this.currentMfaStateKey(this.status()));
  }

  protected currentMfaStateDescription(): string {
    return this.i18n.t(this.currentMfaStateDescriptionKey(this.status()));
  }

  protected activeMethodLabels(): readonly string[] {
    return this.resolveActiveMethods(this.status());
  }

  protected authenticationMethodLabel(status: MfaStatusResponse): string {
    return status.authenticationMethodName || this.i18n.t('mySecurity.values.notAvailable');
  }

  protected emailOtpBadgeKey(status: MfaStatusResponse): I18nKey {
    return status.emailOtpEnabled ? 'mySecurity.values.enabled' : 'mySecurity.values.disabled';
  }

  protected emailOtpBadgeClass(status: MfaStatusResponse): string {
    return status.emailOtpEnabled ? 'my-security-badge my-security-badge--success' : 'my-security-badge my-security-badge--neutral';
  }

  protected totpSetupStateKey(status: MfaStatusResponse): I18nKey {
    if (status.totpConfigured && !status.totpConfirmed) {
      return 'mySecurity.values.pending';
    }

    if (status.totpConfirmed) {
      return 'mySecurity.values.confirmed';
    }

    return 'mySecurity.values.notStarted';
  }

  protected totpBadgeKey(status: MfaStatusResponse): I18nKey {
    if (status.appOtpEnabled) {
      return 'mySecurity.values.enabled';
    }

    if (status.totpConfigured && !status.totpConfirmed) {
      return 'mySecurity.values.pending';
    }

    return 'mySecurity.values.disabled';
  }

  protected totpBadgeClass(status: MfaStatusResponse): string {
    if (status.appOtpEnabled) {
      return 'my-security-badge my-security-badge--success';
    }

    if (status.totpConfigured && !status.totpConfirmed) {
      return 'my-security-badge my-security-badge--warning';
    }

    return 'my-security-badge my-security-badge--neutral';
  }

  protected trustedDevicesCountLabel(status: MfaStatusResponse): string {
    return String(status.trustedDeviceCount);
  }

  protected passwordChangeMethodLabelKey(method: MfaMethod): I18nKey {
    return method === 'EMAIL_OTP' ? 'auth.mfa.methods.emailOtp' : 'auth.mfa.methods.totp';
  }

  protected showPasswordChangeMethodChooser(status: MfaStatusResponse): boolean {
    return this.passwordChangeMethods(status).length > 1;
  }

  protected passwordChangeUnavailableHint(status: MfaStatusResponse): string | null {
    return this.passwordChangeMethods(status).length === 0
      ? this.i18n.t('mySecurity.passwordChange.hints.otpUnavailable')
      : null;
  }

  protected selectPasswordChangeMethod(method: MfaMethod): void {
    this.selectedPasswordChangeMethod.set(method);
    if (method !== 'EMAIL_OTP') {
      this.passwordChangeEmailChallenge.set(null);
      this.clearPasswordChangeEmailOtpCountdown();
    }
  }

  protected passwordChangeMethodDescription(method: MfaMethod): string {
    if (method === 'EMAIL_OTP') {
      const challenge = this.passwordChangeEmailChallenge();
      if (challenge?.destinationMasked) {
        return this.i18n.t('mySecurity.passwordChange.messages.emailCodeSent', {
          destination: challenge.destinationMasked
        });
      }
      return this.i18n.t('mySecurity.passwordChange.messages.emailCodeRequest');
    }

    return this.i18n.t('mySecurity.passwordChange.messages.totpHint');
  }

  protected passwordChangeEmailChallengeExpiry(): string | null {
    const challenge = this.passwordChangeEmailChallenge();
    return challenge
      ? this.i18n.t('mySecurity.passwordChange.messages.challengeExpiresAt', {
          expiresAt: this.formatDateTime(challenge.expiresAt)
        })
      : null;
  }

  protected passwordChangeEmailOtpActionLabel(): string {
    if (!this.passwordChangeEmailChallenge()) {
      return this.i18n.t('mySecurity.passwordChange.actions.sendEmailOtp');
    }

    if (this.passwordChangeEmailOtpCountdown() > 0) {
      return this.i18n.t('mySecurity.passwordChange.actions.resendEmailOtpCountdown', {
        seconds: this.passwordChangeEmailOtpCountdown()
      });
    }

    return this.i18n.t('mySecurity.passwordChange.actions.resendEmailOtp');
  }

  protected requestPasswordChangeEmailOtp(): void {
    if (this.selectedPasswordChangeMethod() !== 'EMAIL_OTP' || this.passwordChangeEmailOtpCountdown() > 0) {
      return;
    }

    this.passwordChangeOtpSending.set(true);
    this.authService.requestPasswordChangeEmailOtp()
      .pipe(finalize(() => this.passwordChangeOtpSending.set(false)))
      .subscribe({
        next: (response) => {
          this.passwordChangeEmailChallenge.set(response);
          this.startPasswordChangeEmailOtpCountdown();
          this.notificationService.success(this.i18n.t('mySecurity.passwordChange.feedback.emailOtpSent'), {
            titleKey: 'alert.title.success'
          });
        },
        error: (error) => this.notifyPasswordChangeError(error)
      });
  }

  protected submitPasswordChange(): void {
    this.passwordChangeSubmitted.set(true);

    if (this.passwordChangeForm.invalid || this.passwordChangeConfirmationMismatch()) {
      this.passwordChangeForm.markAllAsTouched();
      return;
    }

    const selectedMethod = this.selectedPasswordChangeMethod();
    if (selectedMethod === 'EMAIL_OTP' && !this.passwordChangeEmailChallenge()) {
      this.notificationService.error(this.i18n.t('mySecurity.passwordChange.errors.otpRequestRequired'), {
        titleKey: 'alert.title.danger',
        dismissible: true
      });
      return;
    }

    this.passwordChangeSaving.set(true);
    this.authService.changePassword({
      currentPassword: this.passwordChangeForm.controls.currentPassword.getRawValue(),
      newPassword: this.passwordChangeForm.controls.newPassword.getRawValue(),
      confirmNewPassword: this.passwordChangeForm.controls.confirmNewPassword.getRawValue(),
      otpCode: this.passwordChangeForm.controls.otpCode.getRawValue().trim(),
      challengeId: selectedMethod === 'EMAIL_OTP'
        ? this.passwordChangeEmailChallenge()?.challengeId ?? null
        : null
    })
      .pipe(finalize(() => this.passwordChangeSaving.set(false)))
      .subscribe({
        next: () => {
          this.resetPasswordChangeForm();
          this.notificationService.success(this.i18n.t('mySecurity.passwordChange.feedback.success'), {
            titleKey: 'alert.title.success'
          });
        },
        error: (error) => this.notifyPasswordChangeError(error)
      });
  }

  protected hasPasswordChangeOtpError(): boolean {
    const control = this.passwordChangeForm.controls.otpCode;
    return control.invalid && (control.touched || control.dirty || this.passwordChangeSubmitted());
  }

  protected passwordChangeOtpError(): string {
    const control = this.passwordChangeForm.controls.otpCode;
    if (control.hasError('required')) {
      return this.i18n.t('mySecurity.passwordChange.validation.otpRequired');
    }

    return this.i18n.t('mySecurity.passwordChange.validation.otpLength');
  }

  protected passwordChangeConfirmErrorText(): string {
    return this.passwordChangeConfirmationMismatch()
      ? this.i18n.t('mySecurity.passwordChange.validation.confirmMismatch')
      : '';
  }

  protected toggleEmailOtp(): void {
    const status = this.status();
    if (!status) {
      return;
    }

    const nextEnabled = !status.emailOtpEnabled;
    const isAllowed = nextEnabled ? status.canEnableEmailOtp : status.canDisableEmailOtp;
    if (!isAllowed) {
      return;
    }

    this.emailOtpSaving.set(true);
    this.authService.updateEmailOtp(nextEnabled)
      .pipe(finalize(() => this.emailOtpSaving.set(false)))
      .subscribe({
        next: (updatedStatus) => {
          this.status.set(updatedStatus);
          this.configurePasswordChangeMethod(updatedStatus);
          this.notificationService.success(this.i18n.t(
            nextEnabled ? 'mySecurity.feedback.emailOtpEnabled' : 'mySecurity.feedback.emailOtpDisabled'
          ), {
            titleKey: 'alert.title.success'
          });
        },
        error: (error) => this.notifyError(error, 'mySecurity.errors.emailOtp')
      });
  }

  protected startTotpSetup(): void {
    const status = this.status();
    if (!status?.canSetupTotp) {
      return;
    }

    this.pendingTotpSetup.set(null);
    this.showManualTotpKey.set(false);
    this.clearTotpSetupVisuals();
    this.totpSetupLoading.set(true);
    this.authService.startTotpSetup()
      .pipe(finalize(() => this.totpSetupLoading.set(false)))
      .subscribe({
        next: (response) => {
          this.pendingTotpSetup.set(response);
          this.showManualTotpKey.set(false);
          this.totpConfirmForm.reset({ code: '' });
          this.renderTotpQrCode(response.provisioningUri);
        },
        error: (error) => this.notifyError(error, 'mySecurity.errors.totpSetup')
      });
  }

  protected confirmTotp(): void {
    if (this.totpConfirmForm.invalid) {
      this.totpConfirmForm.markAllAsTouched();
      return;
    }

    const code = this.totpConfirmForm.controls.code.getRawValue().trim();
    this.totpConfirming.set(true);
    this.authService.confirmTotpSetup(code)
      .pipe(finalize(() => this.totpConfirming.set(false)))
      .subscribe({
        next: () => {
          this.pendingTotpSetup.set(null);
          this.showManualTotpKey.set(false);
          this.clearTotpSetupVisuals();
          this.totpConfirmForm.reset({ code: '' });
          this.notificationService.success(this.i18n.t('mySecurity.feedback.totpConfirmed'), {
            titleKey: 'alert.title.success'
          });
          this.loadStatus();
        },
        error: (error) => this.notifyError(error, 'mySecurity.errors.totpConfirm')
      });
  }

  protected disableTotp(): void {
    const status = this.status();
    if (!status?.canDisableTotp) {
      return;
    }

    this.totpDisabling.set(true);
    this.authService.disableTotp()
      .pipe(finalize(() => this.totpDisabling.set(false)))
      .subscribe({
        next: (updatedStatus) => {
          this.pendingTotpSetup.set(null);
          this.showManualTotpKey.set(false);
          this.clearTotpSetupVisuals();
          this.totpConfirmForm.reset({ code: '' });
          this.status.set(updatedStatus);
          this.configurePasswordChangeMethod(updatedStatus);
          this.notificationService.success(this.i18n.t('mySecurity.feedback.totpDisabled'), {
            titleKey: 'alert.title.success'
          });
        },
        error: (error) => this.notifyError(error, 'mySecurity.errors.totpDisable')
      });
  }

  protected revokeTrustedDevices(): void {
    const status = this.status();
    if (!status?.canRevokeTrustedDevices) {
      return;
    }

    this.trustedDevicesSaving.set(true);
    this.authService.revokeTrustedDevices()
      .pipe(finalize(() => this.trustedDevicesSaving.set(false)))
      .subscribe({
        next: (updatedStatus) => {
          this.status.set(updatedStatus);
          this.notificationService.success(this.i18n.t('mySecurity.feedback.trustedDevicesRevoked'), {
            titleKey: 'alert.title.success'
          });
        },
        error: (error) => this.notifyError(error, 'mySecurity.errors.trustedDevices')
      });
  }

  protected formatDateTime(value: string | null): string {
    if (!value) {
      return this.i18n.t('mySecurity.values.notAvailable');
    }

    const parsedDate = new Date(value);
    if (Number.isNaN(parsedDate.getTime())) {
      return value;
    }

    return new Intl.DateTimeFormat(this.i18n.language(), {
      dateStyle: 'short',
      timeStyle: 'short'
    }).format(parsedDate);
  }

  protected hasTotpCodeError(): boolean {
    const control = this.totpConfirmForm.controls.code;
    return control.invalid && (control.touched || control.dirty);
  }

  protected totpCodeError(): string {
    return this.i18n.t('mySecurity.validation.totpCode');
  }

  protected policyMessage(status: MfaStatusResponse): string {
    if (!status.stateConsistent) {
      return this.i18n.t('mySecurity.messages.stateInconsistent');
    }

    if (status.strongAuthenticationRequired) {
      return this.i18n.t('mySecurity.messages.strongAuthenticationRequired');
    }

    if (status.mfaRequired) {
      return this.i18n.t('mySecurity.messages.mfaRequired');
    }

    return this.i18n.t('mySecurity.messages.rememberedDevice');
  }

  protected emailOtpActionHint(status: MfaStatusResponse): string | null {
    if (status.emailOtpEnabled && !status.canDisableEmailOtp) {
      if (!status.appOtpEnabled) {
        return this.i18n.t('mySecurity.hints.emailOtpDisableLastMethod');
      }

      return this.i18n.t('mySecurity.hints.emailOtpDisableUnavailable');
    }

    if (!status.emailOtpEnabled && !status.canEnableEmailOtp) {
      return this.i18n.t('mySecurity.hints.emailOtpEnableUnavailable');
    }

    return null;
  }

  protected totpSetupHint(status: MfaStatusResponse): string | null {
    if (!status.canSetupTotp) {
      return this.i18n.t('mySecurity.hints.totpSetupUnavailable');
    }

    return null;
  }

  protected totpDisableHint(status: MfaStatusResponse): string | null {
    if (status.appOtpEnabled && !status.canDisableTotp) {
      if (!status.emailOtpEnabled) {
        return this.i18n.t('mySecurity.hints.totpDisableLastMethod');
      }

      return this.i18n.t('mySecurity.hints.totpDisableUnavailable');
    }

    return null;
  }

  protected trustedDevicesHint(status: MfaStatusResponse): string | null {
    if (!status.canRevokeTrustedDevices && status.trustedDeviceCount > 0) {
      return this.i18n.t('mySecurity.hints.trustedDevicesUnavailable');
    }

    return null;
  }

  protected trustedDevicesEmptyMessage(status: MfaStatusResponse): string | null {
    if (status.trustedDeviceCount === 0) {
      return this.i18n.t('mySecurity.messages.noTrustedDevices');
    }

    return null;
  }

  protected toggleManualTotpKey(): void {
    this.showManualTotpKey.update((current) => !current);
  }

  private loadStatus(): void {
    this.loading.set(true);
    this.loadError.set(false);
    this.authService.getMfaStatus()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (status) => {
          this.status.set(status);
          this.configurePasswordChangeMethod(status);
        },
        error: () => {
          this.status.set(null);
          this.clearTotpSetupVisuals();
          this.loadError.set(true);
        }
      });
  }

  private configurePasswordChangeMethod(status: MfaStatusResponse): void {
    const methods = this.passwordChangeMethods(status);
    const currentMethod = this.selectedPasswordChangeMethod();

    if (!currentMethod || !methods.includes(currentMethod)) {
      this.selectedPasswordChangeMethod.set(methods.includes('TOTP') ? 'TOTP' : methods[0] ?? null);
    }

    if (this.selectedPasswordChangeMethod() !== 'EMAIL_OTP') {
      this.passwordChangeEmailChallenge.set(null);
      this.clearPasswordChangeEmailOtpCountdown();
    }
  }

  private passwordChangeMethods(status: MfaStatusResponse | null): readonly MfaMethod[] {
    if (!status) {
      return [];
    }

    const methods: MfaMethod[] = [];
    if (status.emailOtpEnabled) {
      methods.push('EMAIL_OTP');
    }
    if (status.appOtpEnabled && status.totpConfirmed) {
      methods.push('TOTP');
    }
    return methods;
  }

  private passwordChangeConfirmationMismatch(): boolean {
    const confirmControl = this.passwordChangeForm.controls.confirmNewPassword;
    return confirmControl.getRawValue().length > 0
      && this.passwordChangeForm.controls.newPassword.getRawValue() !== confirmControl.getRawValue();
  }

  private resetPasswordChangeForm(): void {
    this.passwordChangeForm.reset({
      currentPassword: '',
      newPassword: '',
      confirmNewPassword: '',
      otpCode: ''
    });
    this.passwordChangeSubmitted.set(false);
    this.passwordChangeEmailChallenge.set(null);
    this.clearPasswordChangeEmailOtpCountdown();
  }

  private startPasswordChangeEmailOtpCountdown(): void {
    this.clearPasswordChangeEmailOtpCountdown();
    this.passwordChangeEmailOtpCountdown.set(MySecurityComponent.passwordChangeEmailOtpResendSeconds);
    this.passwordChangeEmailOtpCountdownInterval = window.setInterval(() => {
      const nextValue = this.passwordChangeEmailOtpCountdown() - 1;
      if (nextValue <= 0) {
        this.clearPasswordChangeEmailOtpCountdown();
        return;
      }

      this.passwordChangeEmailOtpCountdown.set(nextValue);
    }, 1000);
  }

  private clearPasswordChangeEmailOtpCountdown(): void {
    if (this.passwordChangeEmailOtpCountdownInterval !== null) {
      window.clearInterval(this.passwordChangeEmailOtpCountdownInterval);
      this.passwordChangeEmailOtpCountdownInterval = null;
    }

    this.passwordChangeEmailOtpCountdown.set(0);
  }

  private renderTotpQrCode(provisioningUri: string): void {
    this.totpQrCodeLoading.set(true);
    this.totpQrCodeError.set(false);
    this.totpQrCodeDataUrl.set(null);

    void QRCode.toDataURL(provisioningUri, {
      errorCorrectionLevel: 'M',
      margin: 1,
      width: 208,
      color: {
        dark: '#0f172a',
        light: '#ffffff'
      }
    })
      .then((qrDataUrl) => this.totpQrCodeDataUrl.set(qrDataUrl))
      .catch(() => this.totpQrCodeError.set(true))
      .finally(() => this.totpQrCodeLoading.set(false));
  }

  private clearTotpSetupVisuals(): void {
    this.totpQrCodeDataUrl.set(null);
    this.totpQrCodeLoading.set(false);
    this.totpQrCodeError.set(false);
  }

  private currentMfaStateKey(status: MfaStatusResponse | null): I18nKey {
    if (status?.emailOtpEnabled && status?.appOtpEnabled) {
      return 'mySecurity.state.emailAndTotp';
    }

    if (status?.appOtpEnabled) {
      return 'mySecurity.state.totp';
    }

    if (status?.emailOtpEnabled) {
      return 'mySecurity.state.emailOtp';
    }

    return 'mySecurity.state.passwordOnly';
  }

  private currentMfaStateDescriptionKey(status: MfaStatusResponse | null): I18nKey {
    if (status?.emailOtpEnabled && status?.appOtpEnabled) {
      return 'mySecurity.stateDescriptions.emailAndTotp';
    }

    if (status?.appOtpEnabled) {
      return 'mySecurity.stateDescriptions.totp';
    }

    if (status?.emailOtpEnabled) {
      return 'mySecurity.stateDescriptions.emailOtp';
    }

    return 'mySecurity.stateDescriptions.passwordOnly';
  }

  private resolveActiveMethods(status: MfaStatusResponse | null): readonly string[] {
    if (!status) {
      return [];
    }

    const methods: string[] = [];
    if (status.emailOtpEnabled) {
      methods.push(this.i18n.t('auth.mfa.methods.emailOtp'));
    }
    if (status.appOtpEnabled) {
      methods.push(this.i18n.t('auth.mfa.methods.totp'));
    }
    return methods;
  }

  private notifyPasswordChangeError(error: unknown): void {
    this.notificationService.error(resolveApiErrorMessage(this.i18n, error, {
      fallbackKey: 'mySecurity.passwordChange.errors.generic',
      statusKeys: {
        400: 'mySecurity.passwordChange.errors.generic',
        401: 'mySecurity.passwordChange.errors.generic'
      },
      codeKeys: {
        MY_PASSWORD_CHANGE_CURRENT_PASSWORD_INVALID: 'mySecurity.passwordChange.errors.currentPasswordInvalid',
        MY_PASSWORD_CHANGE_PASSWORD_POLICY_INVALID: 'mySecurity.passwordChange.errors.passwordPolicyInvalid',
        MY_PASSWORD_CHANGE_CONFIRM_MISMATCH: 'mySecurity.passwordChange.errors.confirmMismatch',
        MY_PASSWORD_CHANGE_EMAIL_OTP_REQUIRED: 'mySecurity.passwordChange.errors.otpRequestRequired',
        MY_PASSWORD_CHANGE_EMAIL_OTP_UNAVAILABLE: 'mySecurity.passwordChange.errors.otpUnavailable',
        MY_PASSWORD_CHANGE_TOTP_UNAVAILABLE: 'mySecurity.passwordChange.errors.otpUnavailable',
        MY_PASSWORD_CHANGE_OTP_INVALID: 'mySecurity.passwordChange.errors.otpInvalid'
      }
    }), {
      titleKey: 'alert.title.danger',
      dismissible: true
    });
  }

  private notifyError(error: unknown, fallbackKey: I18nKey): void {
    this.notificationService.error(resolveApiErrorMessage(this.i18n, error, {
      fallbackKey,
      statusKeys: {
        400: fallbackKey,
        403: fallbackKey,
        409: fallbackKey
      }
    }), {
      titleKey: 'alert.title.danger',
      dismissible: true
    });
  }
}
