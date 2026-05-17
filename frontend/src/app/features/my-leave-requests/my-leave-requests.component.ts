import { Component, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { take } from 'rxjs';

import { FROZEN_MODULE_PERMISSION_SUMMARY, ModulePermissionSummary } from '../../core/authorization/permission-summary.models';
import { PermissionSummaryService } from '../../core/authorization/permission-summary.service';
import { AuthService } from '../../core/auth/auth.service';
import { I18nService } from '../../core/i18n/i18n.service';
import { AppButtonComponent } from '../../shared/components/button/app-button.component';

@Component({
  selector: 'app-my-leave-requests',
  imports: [AppButtonComponent],
  templateUrl: './my-leave-requests.component.html',
  styleUrl: './my-leave-requests.component.scss'
})
export class MyLeaveRequestsComponent {
  private readonly authService = inject(AuthService);
  private readonly permissionSummaryService = inject(PermissionSummaryService);
  private readonly router = inject(Router);
  protected readonly i18n = inject(I18nService);

  protected readonly loading = signal(true);
  protected readonly modulePermissions = signal<ModulePermissionSummary>(FROZEN_MODULE_PERMISSION_SUMMARY);

  constructor() {
    this.authService.loadAuthenticatedUser()
      .pipe(take(1))
      .subscribe({
        next: (user) => {
          this.modulePermissions.set(this.permissionSummaryService.summaryForModule(user, 'leave-requests'));
          this.loading.set(false);
        },
        error: () => {
          this.modulePermissions.set(FROZEN_MODULE_PERMISSION_SUMMARY);
          this.loading.set(false);
        }
      });
  }

  protected openCreateForm(): void {
    if (!this.modulePermissions().canCreate) {
      return;
    }

    void this.router.navigate(['/my/leave-requests/new']);
  }
}
