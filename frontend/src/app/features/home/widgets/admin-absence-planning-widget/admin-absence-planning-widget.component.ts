import { Component, EventEmitter, Input, Output } from '@angular/core';

import { AppButtonComponent } from '../../../../shared/components/button/app-button.component';
import { AppStatusBadgeComponent } from '../../../../shared/components/status-badge/app-status-badge.component';
import { DashboardCardComponent } from '../../components/dashboard-card/dashboard-card.component';
import { DashboardEmptyStateComponent } from '../../components/dashboard-empty-state/dashboard-empty-state.component';
import { DashboardMetricBreakdownComponent } from '../../components/dashboard-metric-breakdown/dashboard-metric-breakdown.component';
import { DashboardSkeletonComponent } from '../../components/dashboard-skeleton/dashboard-skeleton.component';
import {
  HomeAdminAbsenceItem,
  HomeAdminAbsencePlanningResponse,
  HomeAdminMonthlySummaryResponse,
  HomeMetricBreakdownItem
} from '../../home.models';
import {
  getLeaveRequestStatusLabelKey,
  getLeaveRequestStatusTone
} from '../../../leave-request/shared/leave-request-status-badge.config';
import { I18nService } from '../../../../core/i18n/i18n.service';

@Component({
  selector: 'app-admin-absence-planning-widget',
  imports: [
    AppButtonComponent,
    AppStatusBadgeComponent,
    DashboardCardComponent,
    DashboardEmptyStateComponent,
    DashboardMetricBreakdownComponent,
    DashboardSkeletonComponent
  ],
  templateUrl: './admin-absence-planning-widget.component.html',
  styleUrl: './admin-absence-planning-widget.component.scss'
})
export class AdminAbsencePlanningWidgetComponent {
  @Input() planning: HomeAdminAbsencePlanningResponse | null = null;
  @Input() monthlySummary: HomeAdminMonthlySummaryResponse | null = null;
  @Input() loading = false;
  @Input() error = false;
  @Input({ required: true }) title = '';
  @Input() subtitle: string | null = null;
  @Input({ required: true }) loadingLabel = '';
  @Input({ required: true }) emptyTitle = '';
  @Input({ required: true }) emptyDescription = '';
  @Input({ required: true }) errorTitle = '';
  @Input({ required: true }) errorDescription = '';
  @Input({ required: true }) openOverviewLabel = '';
  @Input({ required: true }) totalLabel = '';
  @Input({ required: true }) pendingLabel = '';
  @Input({ required: true }) approvedLabel = '';
  @Input({ required: true }) rejectedCancelledLabel = '';
  @Input({ required: true }) imminentLabel = '';

  @Output() openOverview = new EventEmitter<void>();

  constructor(protected readonly i18n: I18nService) {}

  protected summaryMetrics(): readonly HomeMetricBreakdownItem[] {
    const summary = this.monthlySummary;
    if (!summary) {
      return [];
    }

    return [
      { id: 'total', label: this.totalLabel, value: summary.totalRequests, tone: 'info' },
      { id: 'pending', label: this.pendingLabel, value: summary.pendingCount, tone: 'warning' },
      { id: 'approved', label: this.approvedLabel, value: summary.approvedCount, tone: 'success' },
      { id: 'rejectedCancelled', label: this.rejectedCancelledLabel, value: summary.rejectedOrCancelledCount, tone: 'danger' },
      { id: 'imminent', label: this.imminentLabel, value: summary.imminentAbsenceCount, tone: 'neutral' }
    ];
  }

  protected statusLabel(item: HomeAdminAbsenceItem): string {
    return this.i18n.t(getLeaveRequestStatusLabelKey(item.status));
  }

  protected statusTone(item: HomeAdminAbsenceItem) {
    return getLeaveRequestStatusTone(item.status);
  }

  protected periodLabel(item: HomeAdminAbsenceItem): string {
    return `${this.formatDate(item.startDate)} - ${this.formatDate(item.endDate ?? item.startDate)}`;
  }

  protected trackItem(_index: number, item: HomeAdminAbsenceItem): string {
    return item.id;
  }

  private formatDate(value: string): string {
    return new Intl.DateTimeFormat(this.i18n.language()).format(new Date(`${value}T00:00:00`));
  }
}
