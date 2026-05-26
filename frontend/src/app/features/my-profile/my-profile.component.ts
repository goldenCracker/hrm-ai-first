import { Component, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { finalize } from 'rxjs';

import { AuthenticatedUser } from '../../core/auth/auth.models';
import { AuthService } from '../../core/auth/auth.service';
import { I18nKey } from '../../core/i18n/i18n.messages';
import { LanguageCode } from '../../core/i18n/i18n.models';
import { I18nService } from '../../core/i18n/i18n.service';
import { AppButtonComponent } from '../../shared/components/button/app-button.component';
import { AppDetailContentComponent } from '../../shared/components/detail-content/detail-content.component';
import { LookupSelectComponent } from '../../shared/components/lookup-select/lookup-select.component';
import { LookupOption } from '../../shared/lookup/lookup.models';

interface ProfileField {
  readonly labelKey: I18nKey;
  readonly value: string;
}

@Component({
  selector: 'app-my-profile',
  imports: [AppButtonComponent, AppDetailContentComponent, LookupSelectComponent],
  templateUrl: './my-profile.component.html',
  styleUrl: './my-profile.component.scss'
})
export class MyProfileComponent {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);
  protected readonly i18n = inject(I18nService);

  protected readonly loading = signal(true);
  protected readonly loadError = signal(false);
  protected readonly user = signal<AuthenticatedUser | null>(null);
  protected readonly languageLookupOptions = computed<readonly LookupOption[]>(() => {
    this.i18n.language();

    return [
      this.createLanguageOption('it', 'myProfile.language.option.it'),
      this.createLanguageOption('fr', 'myProfile.language.option.fr'),
      this.createLanguageOption('en', 'myProfile.language.option.en')
    ];
  });
  protected readonly languageClosedLabelBuilder = (option: LookupOption): string => option.name || option.code;
  protected readonly languageOptionLabelBuilder = (option: LookupOption): string => option.name || option.code;

  constructor() {
    this.loadProfile();
  }

  protected retry(): void {
    this.loadProfile();
  }

  protected displayName(currentUser: AuthenticatedUser): string {
    return currentUser.displayName?.trim()
      || currentUser.firstName?.trim()
      || currentUser.email;
  }

  protected userInitials(currentUser: AuthenticatedUser): string {
    const source = this.displayName(currentUser).trim();
    const parts = source
      .split(/\s+/)
      .filter(Boolean);
    const initials = parts
      .slice(0, 2)
      .map((part) => part.charAt(0).toUpperCase())
      .join('');
    const compactInitials = source
      .replace(/[^a-zA-Z0-9]/g, '')
      .slice(0, 2)
      .toUpperCase();

    if (parts.length > 1 && initials) {
      return initials;
    }

    return compactInitials || initials || 'U';
  }

  protected generalFields(currentUser: AuthenticatedUser): readonly ProfileField[] {
    return [
      {
        labelKey: 'myProfile.fields.displayName',
        value: this.displayName(currentUser)
      },
      {
        labelKey: 'myProfile.fields.firstName',
        value: this.optionalValue(currentUser.firstName)
      },
      {
        labelKey: 'myProfile.fields.emailUsername',
        value: currentUser.email
      },
      {
        labelKey: 'myProfile.fields.userType',
        value: this.userTypeValue(currentUser.userType)
      }
    ];
  }

  protected updateLanguage(language: string): void {
    this.i18n.setLanguage(language as LanguageCode);
  }

  protected openSecurity(): void {
    void this.router.navigateByUrl('/my/security');
  }

  protected openChangePassword(): void {
    void this.router.navigateByUrl('/my/security');
  }

  private loadProfile(): void {
    this.loading.set(true);
    this.loadError.set(false);

    this.authService.loadAuthenticatedUser()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (currentUser) => {
          this.user.set(currentUser);
        },
        error: () => {
          this.user.set(null);
          this.loadError.set(true);
        }
      });
  }

  private optionalValue(value: string | null | undefined): string {
    return value?.trim() || this.i18n.t('myProfile.values.notAvailable');
  }

  private createLanguageOption(code: LanguageCode, labelKey: I18nKey): LookupOption {
    return {
      id: code,
      code: code.toUpperCase(),
      name: this.i18n.t(labelKey)
    };
  }

  private userTypeValue(userType: string | null | undefined): string {
    switch (userType?.trim().toUpperCase()) {
      case 'EMPLOYEE':
        return this.i18n.t('myProfile.userType.employee');
      case 'TENANT_USER':
        return this.i18n.t('myProfile.userType.tenantUser');
      case 'TENANT_ADMIN':
        return this.i18n.t('myProfile.userType.tenantAdmin');
      case 'PLATFORM_OPERATOR':
        return this.i18n.t('myProfile.userType.platformOperator');
      case 'SUPER_ADMIN':
      case 'PLATFORM_SUPER_ADMIN':
        return this.i18n.t('myProfile.userType.platformSuperAdmin');
      default:
        return this.optionalValue(userType);
    }
  }
}
