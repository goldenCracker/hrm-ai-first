import { Component, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { finalize } from 'rxjs';

import { AuthenticatedUser } from '../../core/auth/auth.models';
import { AuthService } from '../../core/auth/auth.service';
import { I18nKey } from '../../core/i18n/i18n.messages';
import { I18nService } from '../../core/i18n/i18n.service';
import { AppButtonComponent } from '../../shared/components/button/app-button.component';
import { AppDetailContentComponent } from '../../shared/components/detail-content/detail-content.component';

interface ProfileField {
  readonly labelKey: I18nKey;
  readonly value: string;
}

@Component({
  selector: 'app-my-profile',
  imports: [AppButtonComponent, AppDetailContentComponent],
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

  protected personalFields(currentUser: AuthenticatedUser): readonly ProfileField[] {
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
      }
    ];
  }

  protected openSecurity(): void {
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
}
