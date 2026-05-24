import { Component, Input } from '@angular/core';

import { DashboardCardComponent } from '../../components/dashboard-card/dashboard-card.component';
import { DashboardEmptyStateComponent } from '../../components/dashboard-empty-state/dashboard-empty-state.component';
import { DashboardMetricBreakdownComponent } from '../../components/dashboard-metric-breakdown/dashboard-metric-breakdown.component';
import { DashboardSkeletonComponent } from '../../components/dashboard-skeleton/dashboard-skeleton.component';
import { HomeEmployeeSummaryResponse, HomeMetricBreakdownItem } from '../../home.models';

@Component({
  selector: 'app-employee-absence-summary-widget',
  imports: [
    DashboardCardComponent,
    DashboardEmptyStateComponent,
    DashboardMetricBreakdownComponent,
    DashboardSkeletonComponent
  ],
  templateUrl: './employee-absence-summary-widget.component.html'
})
export class EmployeeAbsenceSummaryWidgetComponent {
  @Input() summary: HomeEmployeeSummaryResponse | null = null;
  @Input() loading = false;
  @Input() error = false;
  @Input({ required: true }) title = '';
  @Input() subtitle: string | null = null;
  @Input({ required: true }) loadingLabel = '';
  @Input({ required: true }) errorTitle = '';
  @Input({ required: true }) errorDescription = '';
  @Input({ required: true }) takenLabel = '';
  @Input({ required: true }) approvedFutureLabel = '';
  @Input({ required: true }) pendingLabel = '';
  @Input({ required: true }) rejectedCancelledLabel = '';
  @Input({ required: true }) totalLabel = '';

  protected metrics(): readonly HomeMetricBreakdownItem[] {
    const summary = this.summary;
    if (!summary) {
      return [];
    }

    return [
      { id: 'taken', label: this.takenLabel, value: summary.takenCount, tone: 'neutral' },
      { id: 'approvedFuture', label: this.approvedFutureLabel, value: summary.approvedFutureCount, tone: 'success' },
      { id: 'pending', label: this.pendingLabel, value: summary.pendingCount, tone: 'warning' },
      { id: 'rejectedCancelled', label: this.rejectedCancelledLabel, value: summary.rejectedOrCancelledCount, tone: 'danger' },
      { id: 'total', label: this.totalLabel, value: summary.totalPersonalAbsences, tone: 'info' }
    ];
  }
}
