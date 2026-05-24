import { Component, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { finalize, forkJoin, take } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { AuthenticatedUser } from '../../core/auth/auth.models';
import { FROZEN_MODULE_PERMISSION_SUMMARY, ModulePermissionSummary } from '../../core/authorization/permission-summary.models';
import { PermissionSummaryService } from '../../core/authorization/permission-summary.service';
import { I18nKey } from '../../core/i18n/i18n.messages';
import { I18nService } from '../../core/i18n/i18n.service';
import { SelfServiceEmployeeLinkNoticeComponent } from '../../shared/components/self-service-employee-link-notice/self-service-employee-link-notice.component';
import { AdminAbsencePlanningWidgetComponent } from './widgets/admin-absence-planning-widget/admin-absence-planning-widget.component';
import { EmployeeAbsenceSummaryWidgetComponent } from './widgets/employee-absence-summary-widget/employee-absence-summary-widget.component';
import { EmployeeAbsenceTimelineWidgetComponent } from './widgets/employee-absence-timeline-widget/employee-absence-timeline-widget.component';
import { PendingRequestsWidgetComponent } from './widgets/pending-requests-widget/pending-requests-widget.component';
import {
  HomeAdminAbsencePlanningResponse,
  HomeAdminMonthlySummaryResponse,
  HomeAdminPendingRequestsResponse,
  HomeEmployeeSummaryResponse,
  HomeEmployeeTimelineResponse
} from './home.models';
import { HomeService } from './home.service';

@Component({
  selector: 'app-home',
  imports: [
    AdminAbsencePlanningWidgetComponent,
    EmployeeAbsenceSummaryWidgetComponent,
    EmployeeAbsenceTimelineWidgetComponent,
    PendingRequestsWidgetComponent,
    SelfServiceEmployeeLinkNoticeComponent
  ],
  templateUrl: './home.component.html',
  styleUrl: './home.component.scss'
})
export class HomeComponent {
  private readonly authService = inject(AuthService);
  private readonly permissionSummaryService = inject(PermissionSummaryService);
  private readonly homeService = inject(HomeService);
  private readonly router = inject(Router);
  protected readonly i18n = inject(I18nService);

  protected readonly loadingUser = signal(true);
  protected readonly employeeLoading = signal(false);
  protected readonly employeeError = signal(false);
  protected readonly employeeMissingLink = signal(false);
  protected readonly adminLoading = signal(false);
  protected readonly adminError = signal(false);
  protected readonly authenticatedUser = signal<AuthenticatedUser | null>(null);
  protected readonly myLeaveRequestsPermissions = signal<ModulePermissionSummary>(FROZEN_MODULE_PERMISSION_SUMMARY);
  protected readonly leaveRequestAdministrationPermissions = signal<ModulePermissionSummary>(FROZEN_MODULE_PERMISSION_SUMMARY);
  protected readonly employeeTimeline = signal<HomeEmployeeTimelineResponse | null>(null);
  protected readonly employeeSummary = signal<HomeEmployeeSummaryResponse | null>(null);
  protected readonly adminPendingRequests = signal<HomeAdminPendingRequestsResponse | null>(null);
  protected readonly adminAbsencePlanning = signal<HomeAdminAbsencePlanningResponse | null>(null);
  protected readonly adminMonthlySummary = signal<HomeAdminMonthlySummaryResponse | null>(null);

  protected readonly canViewEmployeeArea = computed(() => this.myLeaveRequestsPermissions().canView);
  protected readonly canCreateEmployeeRequest = computed(() => this.myLeaveRequestsPermissions().canCreate);
  protected readonly canViewAdminArea = computed(() => this.leaveRequestAdministrationPermissions().canView);
  protected readonly greetingTitle = computed(() => {
    this.i18n.language();

    const greeting = this.i18n.t(this.greetingKeyForCurrentTime());
    const recipient = this.greetingRecipient(this.authenticatedUser());
    if (!recipient) {
      return greeting;
    }

    return this.i18n.t('home.dashboard.greeting.withName', {
      greeting,
      name: recipient
    });
  });
  protected readonly showNoContentState = computed(() =>
    !this.loadingUser() && !this.canViewEmployeeArea() && !this.canViewAdminArea()
  );

  constructor() {
    this.load();
  }

  protected retryEmployee(): void {
    this.loadEmployeeDashboard();
  }

  protected openCreateRequest(): void {
    if (!this.canCreateEmployeeRequest()) {
      return;
    }

    void this.router.navigate(['/my/leave-requests/new']);
  }

  protected openMyLeaveRequests(): void {
    void this.router.navigate(['/my/leave-requests']);
  }

  protected openAdminLeaveRequests(): void {
    void this.router.navigate(['/admin/leave-requests']);
  }

  protected openAdminAbsenceOverview(): void {
    void this.router.navigate(['/admin/leave-requests/overview']);
  }

  private load(): void {
    this.loadingUser.set(true);
    this.authService.loadAuthenticatedUser()
      .pipe(
        take(1),
        finalize(() => this.loadingUser.set(false))
      )
      .subscribe({
        next: (user) => {
          this.authenticatedUser.set(user);
          this.myLeaveRequestsPermissions.set(this.permissionSummaryService.summaryForModule(user, 'my-leave-requests'));
          this.leaveRequestAdministrationPermissions.set(
            this.permissionSummaryService.summaryForModule(user, 'leave-request-administration')
          );

          if (this.canViewEmployeeArea()) {
            this.loadEmployeeDashboard();
          }

          if (this.canViewAdminArea()) {
            this.loadAdminDashboard();
          }
        },
        error: () => {
          this.authenticatedUser.set(null);
          this.myLeaveRequestsPermissions.set(FROZEN_MODULE_PERMISSION_SUMMARY);
          this.leaveRequestAdministrationPermissions.set(FROZEN_MODULE_PERMISSION_SUMMARY);
        }
      });
  }

  private greetingKeyForCurrentTime(): I18nKey {
    const hour = new Date().getHours();
    return hour >= 5 && hour < 18
      ? 'home.dashboard.greeting.morning'
      : 'home.dashboard.greeting.evening';
  }

  private greetingRecipient(user: AuthenticatedUser | null): string | null {
    const firstName = user?.firstName?.trim();
    const displayName = user?.displayName?.trim();
    const email = user?.email?.trim() ?? '';
    if (firstName) {
      return firstName;
    }

    const firstNameFromEmail = this.firstNameFromEmail(email);
    if (displayName && !this.isEmailAddress(displayName, email)) {
      const firstNameFromDisplayName = this.firstToken(displayName);
      if (firstNameFromDisplayName && displayName.includes(' ')) {
        return firstNameFromDisplayName;
      }

      return firstNameFromEmail ?? firstNameFromDisplayName ?? displayName;
    }

    return firstNameFromEmail ?? this.humanizeEmailRecipient(email) ?? (email || null);
  }

  private isEmailAddress(candidate: string, email: string): boolean {
    if (!candidate) {
      return false;
    }

    return email.length > 0 && candidate.localeCompare(email, undefined, { sensitivity: 'accent' }) === 0;
  }

  private humanizeEmailRecipient(email: string): string | null {
    if (!email) {
      return null;
    }

    const localPart = email.split('@')[0]?.trim() ?? '';
    if (!localPart) {
      return null;
    }

    const tokens = localPart
      .replace(/[._-]+/g, ' ')
      .split(/\s+/)
      .map((token) => token.replace(/[^a-zA-Z0-9]/g, '').trim())
      .filter((token) => token.length > 0);
    if (tokens.length === 0) {
      return null;
    }

    return tokens
      .map((token) => token.charAt(0).toUpperCase() + token.slice(1).toLowerCase())
      .join(' ');
  }

  private firstNameFromEmail(email: string): string | null {
    const humanizedEmail = this.humanizeEmailRecipient(email);
    return this.firstToken(humanizedEmail);
  }

  private firstToken(value: string | null): string | null {
    const normalized = value?.trim() ?? '';
    if (!normalized) {
      return null;
    }

    const token = normalized.split(/\s+/)[0]?.trim() ?? '';
    return token || null;
  }

  private loadEmployeeDashboard(): void {
    this.employeeLoading.set(true);
    this.employeeError.set(false);
    this.employeeMissingLink.set(false);

    forkJoin({
      timeline: this.homeService.findEmployeeTimeline(),
      summary: this.homeService.findEmployeeSummary()
    })
      .pipe(finalize(() => this.employeeLoading.set(false)))
      .subscribe({
        next: ({ timeline, summary }) => {
          this.employeeTimeline.set(timeline);
          this.employeeSummary.set(summary);
        },
        error: (error) => {
          this.employeeTimeline.set(null);
          this.employeeSummary.set(null);
          this.employeeMissingLink.set(this.isMissingEmployeeLinkError(error));
          this.employeeError.set(true);
        }
      });
  }

  private loadAdminDashboard(): void {
    this.adminLoading.set(true);
    this.adminError.set(false);

    forkJoin({
      pendingRequests: this.homeService.findAdminPendingRequests(),
      absencePlanning: this.homeService.findAdminAbsencePlanning(),
      monthlySummary: this.homeService.findAdminMonthlySummary()
    })
      .pipe(finalize(() => this.adminLoading.set(false)))
      .subscribe({
        next: ({ pendingRequests, absencePlanning, monthlySummary }) => {
          this.adminPendingRequests.set(pendingRequests);
          this.adminAbsencePlanning.set(absencePlanning);
          this.adminMonthlySummary.set(monthlySummary);
        },
        error: () => {
          this.adminPendingRequests.set(null);
          this.adminAbsencePlanning.set(null);
          this.adminMonthlySummary.set(null);
          this.adminError.set(true);
        }
      });
  }

  private isMissingEmployeeLinkError(error: unknown): boolean {
    const code = String((error as { error?: { code?: unknown }; code?: unknown })?.error?.code
      ?? (error as { code?: unknown })?.code
      ?? '').trim();
    return code === 'SELF_SERVICE_EMPLOYEE_LINK_REQUIRED';
  }
}
