import { Component, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { finalize, forkJoin, take } from 'rxjs';

import { FROZEN_MODULE_PERMISSION_SUMMARY, ModulePermissionSummary } from '../../core/authorization/permission-summary.models';
import { PermissionSummaryService } from '../../core/authorization/permission-summary.service';
import { AuthService } from '../../core/auth/auth.service';
import { resolveApiErrorMessage } from '../../core/i18n/api-error-message.util';
import { I18nKey } from '../../core/i18n/i18n.messages';
import { I18nService } from '../../core/i18n/i18n.service';
import { AppButtonComponent } from '../../shared/components/button/app-button.component';
import { SelfServiceEmployeeLinkNoticeComponent } from '../../shared/components/self-service-employee-link-notice/self-service-employee-link-notice.component';
import { AppStatusBadgeComponent } from '../../shared/components/status-badge/app-status-badge.component';
import { NotificationService } from '../../shared/feedback/notification.service';
import {
  getLeaveRequestStatusLabelKey,
  getLeaveRequestStatusTone
} from '../leave-request/shared/leave-request-status-badge.config';
import {
  getHalfDayPeriodLabelKey
} from '../leave-request/shared/leave-request-duration-mode';
import { MyLeaveRequest, MyLeaveRequestStatus } from './my-leave-requests.models';
import { MyLeaveRequestsService } from './my-leave-requests.service';

const OPEN_STATUS_PRIORITY: Record<MyLeaveRequestStatus, number> = {
  DRAFT: 0,
  SUBMITTED: 1,
  APPROVED: 2,
  REJECTED: 3,
  CANCELLED: 4
};

type WorkflowStepId = 'DRAFT' | 'SUBMITTED' | 'OUTCOME';
type WorkflowStepTone = 'draft' | 'submitted' | 'approved' | 'rejected' | 'cancelled' | 'complete' | 'pending';

interface WorkflowTimelineStep {
  id: WorkflowStepId;
  label: string;
  completed: boolean;
  current: boolean;
  tone: WorkflowStepTone;
  connectorTone: WorkflowStepTone;
}

@Component({
  selector: 'app-my-leave-requests',
  imports: [AppButtonComponent, AppStatusBadgeComponent, SelfServiceEmployeeLinkNoticeComponent],
  templateUrl: './my-leave-requests.component.html',
  styleUrl: './my-leave-requests.component.scss'
})
export class MyLeaveRequestsComponent {
  private readonly authService = inject(AuthService);
  private readonly permissionSummaryService = inject(PermissionSummaryService);
  private readonly myLeaveRequestsService = inject(MyLeaveRequestsService);
  private readonly notificationService = inject(NotificationService);
  private readonly router = inject(Router);
  protected readonly i18n = inject(I18nService);

  protected readonly loading = signal(true);
  protected readonly loadError = signal(false);
  protected readonly missingEmployeeLink = signal(false);
  protected readonly modulePermissions = signal<ModulePermissionSummary>(FROZEN_MODULE_PERMISSION_SUMMARY);
  protected readonly requests = signal<readonly MyLeaveRequest[]>([]);
  protected readonly selectedRequestId = signal<string | null>(null);
  protected readonly submittingRequestId = signal<string | null>(null);
  protected readonly cancellingRequestId = signal<string | null>(null);

  protected readonly openRequests = computed(() => this.sortOpenRequests(
    this.requests().filter((request) => this.isOpenRequest(request))
  ));
  protected readonly draftRequests = computed(() => this.openRequests()
    .filter((request) => request.status === 'DRAFT'));
  protected readonly historyRequests = computed(() => this.sortHistoryRequests(
    this.requests().filter((request) => this.isHistoryRequest(request))
  ));
  protected readonly selectedRequest = computed(() => {
    const selectedId = this.selectedRequestId();
    if (!selectedId) {
      return null;
    }

    return this.requests().find((request) => request.id === selectedId) ?? null;
  });

  constructor() {
    this.load();
  }

  protected openCreateForm(): void {
    if (!this.modulePermissions().canCreate) {
      return;
    }

    void this.router.navigate(['/my/leave-requests/new']);
  }

  protected retry(): void {
    this.load();
  }

  protected selectRequest(request: MyLeaveRequest): void {
    this.selectedRequestId.set(request.id);
  }

  protected editRequest(request: MyLeaveRequest): void {
    if (!this.canEdit(request)) {
      return;
    }

    void this.router.navigate(['/my/leave-requests', request.id, 'edit']);
  }

  protected submitRequest(request: MyLeaveRequest): void {
    if (!this.canSubmit(request)) {
      return;
    }

    this.submittingRequestId.set(request.id);
    this.myLeaveRequestsService.submitLeaveRequest(request.id)
      .pipe(finalize(() => this.submittingRequestId.set(null)))
      .subscribe({
        next: (updatedRequest) => {
          this.notificationService.success(this.i18n.t('myLeaveRequests.feedback.submitted'), {
            titleKey: 'alert.title.success'
          });
          this.replaceRequest(updatedRequest);
          this.refreshKeepingSelection(updatedRequest.id);
        },
        error: (error) => this.notifyApiError(error, 'myLeaveRequests.errors.submit')
      });
  }

  protected cancelRequest(request: MyLeaveRequest): void {
    if (!this.canCancel(request)) {
      return;
    }

    this.cancellingRequestId.set(request.id);
    this.myLeaveRequestsService.cancelLeaveRequest(request.id)
      .pipe(finalize(() => this.cancellingRequestId.set(null)))
      .subscribe({
        next: (updatedRequest) => {
          this.notificationService.success(this.i18n.t('myLeaveRequests.feedback.cancelled'), {
            titleKey: 'alert.title.success'
          });
          this.replaceRequest(updatedRequest);
          this.refreshKeepingSelection(null);
        },
        error: (error) => this.notifyApiError(error, 'myLeaveRequests.errors.cancel')
      });
  }

  protected canEdit(request: MyLeaveRequest): boolean {
    return request.status === 'DRAFT' && this.modulePermissions().canUpdate && !this.actionInProgress(request);
  }

  protected canSubmit(request: MyLeaveRequest): boolean {
    return request.status === 'DRAFT' && this.modulePermissions().canUpdate && !this.actionInProgress(request);
  }

  protected canCancel(request: MyLeaveRequest): boolean {
    return (request.status === 'DRAFT' || request.status === 'SUBMITTED')
      && this.modulePermissions().canUpdate
      && !this.actionInProgress(request);
  }

  protected actionInProgress(request: MyLeaveRequest): boolean {
    return this.submittingRequestId() === request.id || this.cancellingRequestId() === request.id;
  }

  protected isSubmitting(request: MyLeaveRequest): boolean {
    return this.submittingRequestId() === request.id;
  }

  protected isCancelling(request: MyLeaveRequest): boolean {
    return this.cancellingRequestId() === request.id;
  }

  protected statusLabel(status: MyLeaveRequestStatus): string {
    return this.i18n.t(getLeaveRequestStatusLabelKey(status));
  }

  protected statusBadgeTone(status: MyLeaveRequestStatus) {
    return getLeaveRequestStatusTone(status);
  }

  protected formatPeriod(request: MyLeaveRequest): string {
    if (request.durationMode === 'HOURLY' && request.startTime && request.endTime) {
      return `${this.formatDate(request.startDate)} ${request.startTime.slice(0, 5)} - ${request.endTime.slice(0, 5)}`;
    }

    if (request.durationMode === 'HALF_DAY' && request.halfDayPeriod) {
      return `${this.formatDate(request.startDate)} - ${this.i18n.t(getHalfDayPeriodLabelKey(request.halfDayPeriod))}`;
    }

    return `${this.formatDate(request.startDate)} - ${this.formatDate(request.endDate)}`;
  }

  protected formatDate(value: string | null | undefined): string {
    if (!value) {
      return this.i18n.t('myLeaveRequests.values.notAvailable');
    }

    return new Intl.DateTimeFormat(this.i18n.language()).format(new Date(`${value}T00:00:00`));
  }

  protected requestTypeName(request: MyLeaveRequest): string {
    return request.leaveRequestType?.name ?? this.i18n.t('myLeaveRequests.values.notAvailable');
  }

  protected durationLabel(request: MyLeaveRequest): string {
    if (request.durationMode === 'HOURLY' && request.durationHours != null && String(request.durationHours).trim() !== '') {
      const unitKey: I18nKey = Number(request.durationHours) === 1
        ? 'myLeaveRequests.values.hour'
        : 'myLeaveRequests.values.hours';
      return `${request.durationHours} ${this.i18n.t(unitKey)}`;
    }

    if (request.durationMode === 'HALF_DAY') {
      return request.halfDayPeriod
        ? `0.5 ${this.i18n.t(getHalfDayPeriodLabelKey(request.halfDayPeriod))}`
        : '0.5';
    }

    if (request.durationDays == null || String(request.durationDays).trim() === '') {
      return this.i18n.t('myLeaveRequests.values.notAvailable');
    }

    const duration = Number(request.durationDays);
    const unitKey: I18nKey = duration === 1
      ? 'myLeaveRequests.values.day'
      : 'myLeaveRequests.values.days';

    return `${request.durationDays} ${this.i18n.t(unitKey)}`;
  }

  protected updatedLabel(request: MyLeaveRequest): string {
    return this.formatDateTime(request.updatedAt || request.createdAt);
  }

  protected workflowTimeline(request: MyLeaveRequest): readonly WorkflowTimelineStep[] {
    const outcomeStatus = this.workflowOutcomeStatus(request.status);

    return [
      {
        id: 'DRAFT',
        label: this.statusLabel('DRAFT'),
        completed: request.status !== 'DRAFT',
        current: request.status === 'DRAFT',
        tone: request.status === 'DRAFT' ? 'draft' : 'complete',
        connectorTone: request.status === 'DRAFT' ? 'pending' : 'submitted'
      },
      {
        id: 'SUBMITTED',
        label: this.statusLabel('SUBMITTED'),
        completed: outcomeStatus !== null,
        current: request.status === 'SUBMITTED',
        tone: request.status === 'SUBMITTED' ? 'submitted' : outcomeStatus ? 'complete' : 'pending',
        connectorTone: outcomeStatus ? this.statusTone(outcomeStatus) : 'pending'
      },
      {
        id: 'OUTCOME',
        label: outcomeStatus ? this.statusLabel(outcomeStatus) : this.i18n.t('myLeaveRequests.timeline.outcome'),
        completed: false,
        current: outcomeStatus !== null,
        tone: outcomeStatus ? this.statusTone(outcomeStatus) : 'pending',
        connectorTone: 'pending'
      }
    ];
  }

  protected trackRequest(_index: number, request: MyLeaveRequest): string {
    return request.id;
  }

  protected trackStep(_index: number, step: WorkflowTimelineStep): string {
    return step.id;
  }

  private load(): void {
    this.loading.set(true);
    this.loadError.set(false);
    this.missingEmployeeLink.set(false);

    forkJoin({
      user: this.authService.loadAuthenticatedUser().pipe(take(1)),
      requests: this.myLeaveRequestsService.findMyLeaveRequests()
    })
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: ({ user, requests }) => {
          this.modulePermissions.set(this.permissionSummaryService.summaryForModule(user, 'my-leave-requests'));
          this.requests.set(requests);
          this.applyInitialSelection();
        },
        error: (error) => {
          this.modulePermissions.set(FROZEN_MODULE_PERMISSION_SUMMARY);
          this.requests.set([]);
          this.selectedRequestId.set(null);
          this.missingEmployeeLink.set(this.isMissingEmployeeLinkError(error));
          this.loadError.set(true);
        }
      });
  }

  private refreshKeepingSelection(preferredSelectedId: string | null): void {
    this.myLeaveRequestsService.findMyLeaveRequests()
      .pipe(take(1))
      .subscribe({
        next: (requests) => {
          this.requests.set(requests);
          this.applyInitialSelection(preferredSelectedId);
        },
        error: (error) => this.notifyApiError(error, 'myLeaveRequests.errors.load')
      });
  }

  private replaceRequest(updatedRequest: MyLeaveRequest): void {
    this.requests.set(this.requests().map((request) => request.id === updatedRequest.id ? updatedRequest : request));
  }

  private applyInitialSelection(preferredSelectedId: string | null = this.selectedRequestId()): void {
    const openRequests = this.openRequests();
    if (openRequests.length === 0) {
      this.selectedRequestId.set(null);
      return;
    }

    if (preferredSelectedId && openRequests.some((request) => request.id === preferredSelectedId)) {
      this.selectedRequestId.set(preferredSelectedId);
      return;
    }

    this.selectedRequestId.set(openRequests[0]?.id ?? null);
  }

  private isOpenRequest(request: MyLeaveRequest): boolean {
    if (request.status === 'DRAFT' || request.status === 'SUBMITTED') {
      return true;
    }

    return request.status === 'APPROVED' && request.endDate >= this.todayIsoDate();
  }

  private isHistoryRequest(request: MyLeaveRequest): boolean {
    if (request.status === 'REJECTED' || request.status === 'CANCELLED') {
      return true;
    }

    return request.status === 'APPROVED' && request.endDate < this.todayIsoDate();
  }

  private sortOpenRequests(requests: readonly MyLeaveRequest[]): readonly MyLeaveRequest[] {
    return [...requests].sort((left, right) => {
      const priorityDelta = OPEN_STATUS_PRIORITY[left.status] - OPEN_STATUS_PRIORITY[right.status];
      if (priorityDelta !== 0) {
        return priorityDelta;
      }

      return this.timestamp(right.updatedAt || right.createdAt || right.endDate)
        - this.timestamp(left.updatedAt || left.createdAt || left.endDate);
    });
  }

  private sortHistoryRequests(requests: readonly MyLeaveRequest[]): readonly MyLeaveRequest[] {
    return [...requests].sort((left, right) => {
      const rightTimestamp = this.timestamp(right.updatedAt || right.endDate);
      const leftTimestamp = this.timestamp(left.updatedAt || left.endDate);
      return rightTimestamp - leftTimestamp;
    });
  }

  private todayIsoDate(): string {
    const now = new Date();
    return `${now.getFullYear()}-${this.pad(now.getMonth() + 1)}-${this.pad(now.getDate())}`;
  }

  private formatDateTime(value: string | null | undefined): string {
    if (!value) {
      return this.i18n.t('myLeaveRequests.values.notAvailable');
    }

    return new Intl.DateTimeFormat(this.i18n.language(), {
      dateStyle: 'short',
      timeStyle: 'short'
    }).format(new Date(value));
  }

  private timestamp(value: string | null | undefined): number {
    if (!value) {
      return 0;
    }

    const parsed = new Date(value.includes('T') ? value : `${value}T00:00:00`).getTime();
    return Number.isFinite(parsed) ? parsed : 0;
  }

  private notifyApiError(error: unknown, fallbackKey: I18nKey): void {
    this.notificationService.error(resolveApiErrorMessage(this.i18n, error, {
      fallbackKey,
      codeKeys: {
        SELF_SERVICE_EMPLOYEE_LINK_REQUIRED: 'myLeaveRequests.errors.missingEmployeeLink'
      },
      statusKeys: {
        400: fallbackKey,
        404: fallbackKey,
        409: fallbackKey
      }
    }), {
      titleKey: 'alert.title.danger',
      dismissible: true
    });
  }

  private workflowOutcomeStatus(status: MyLeaveRequestStatus): 'APPROVED' | 'REJECTED' | 'CANCELLED' | null {
    if (status === 'APPROVED' || status === 'REJECTED' || status === 'CANCELLED') {
      return status;
    }

    return null;
  }

  private statusTone(status: 'APPROVED' | 'REJECTED' | 'CANCELLED'): WorkflowStepTone {
    switch (status) {
      case 'APPROVED':
        return 'approved';
      case 'REJECTED':
        return 'rejected';
      case 'CANCELLED':
        return 'cancelled';
    }
  }

  private pad(value: number): string {
    return String(value).padStart(2, '0');
  }

  private isMissingEmployeeLinkError(error: unknown): boolean {
    const code = String((error as { error?: { code?: unknown }; code?: unknown })?.error?.code
      ?? (error as { code?: unknown })?.code
      ?? '').trim();
    return code === 'SELF_SERVICE_EMPLOYEE_LINK_REQUIRED';
  }
}
