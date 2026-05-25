import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import * as QRCode from 'qrcode';

import { AuthService } from '../../core/auth/auth.service';
import { MfaStatusResponse, MfaTotpSetupResponse } from '../../core/auth/auth.models';
import { resolveApiErrorMessage } from '../../core/i18n/api-error-message.util';
import { I18nKey } from '../../core/i18n/i18n.messages';
import { I18nService } from '../../core/i18n/i18n.service';
import { AppButtonComponent } from '../../shared/components/button/app-button.component';
import { AppDetailContentComponent } from '../../shared/components/detail-content/detail-content.component';
import { NotificationService } from '../../shared/feedback/notification.service';

@Component({
  selector: 'app-my-security',
  imports: [ReactiveFormsModule, AppButtonComponent, AppDetailContentComponent],
  templateUrl: './my-security.component.html',
  styleUrl: './my-security.component.scss'
})
export class MySecurityComponent {
  private readonly authService = inject(AuthService);
  private readonly formBuilder = inject(NonNullableFormBuilder);
  private readonly notificationService = inject(NotificationService);
  protected readonly i18n = inject(I18nService);

  protected readonly loading = signal(true);
  protected readonly loadError = signal(false);
  protected readonly emailOtpSaving = signal(false);
  protected readonly totpSetupLoading = signal(false);
  protected readonly totpConfirming = signal(false);
  protected readonly totpDisabling = signal(false);
  protected readonly trustedDevicesSaving = signal(false);
  protected readonly totpQrCodeDataUrl = signal<string | null>(null);
  protected readonly totpQrCodeLoading = signal(false);
  protected readonly totpQrCodeError = signal(false);
  protected readonly showManualTotpKey = signal(false);
  protected readonly status = signal<MfaStatusResponse | null>(null);
  protected readonly pendingTotpSetup = signal<MfaTotpSetupResponse | null>(null);
  protected readonly totpConfirmForm = this.formBuilder.group({
    code: ['', [Validators.required, Validators.pattern(/^\d{6}$/)]]
  });

  constructor() {
    this.loadStatus();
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
        next: (status) => this.status.set(status),
        error: () => {
          this.status.set(null);
          this.clearTotpSetupVisuals();
          this.loadError.set(true);
        }
      });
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
