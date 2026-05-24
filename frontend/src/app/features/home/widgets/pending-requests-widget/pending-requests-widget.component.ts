import { Component, EventEmitter, Input, Output } from '@angular/core';

import { AppButtonComponent } from '../../../../shared/components/button/app-button.component';
import { AppStatusBadgeComponent } from '../../../../shared/components/status-badge/app-status-badge.component';
import { DashboardCardComponent } from '../../components/dashboard-card/dashboard-card.component';
import { DashboardEmptyStateComponent } from '../../components/dashboard-empty-state/dashboard-empty-state.component';
import { DashboardSkeletonComponent } from '../../components/dashboard-skeleton/dashboard-skeleton.component';
import { HomeAdminPendingRequestsResponse, HomePendingRequestItem } from '../../home.models';
import {
  getLeaveRequestStatusLabelKey,
  getLeaveRequestStatusTone
} from '../../../leave-request/shared/leave-request-status-badge.config';
import { I18nService } from '../../../../core/i18n/i18n.service';

@Component({
  selector: 'app-pending-requests-widget',
  imports: [
    AppButtonComponent,
    AppStatusBadgeComponent,
    DashboardCardComponent,
    DashboardEmptyStateComponent,
    DashboardSkeletonComponent
  ],
  templateUrl: './pending-requests-widget.component.html',
  styleUrl: './pending-requests-widget.component.scss'
})
export class PendingRequestsWidgetComponent {
  @Input() pendingRequests: HomeAdminPendingRequestsResponse | null = null;
  @Input() loading = false;
  @Input() error = false;
  @Input({ required: true }) title = '';
  @Input() subtitle: string | null = null;
  @Input({ required: true }) loadingLabel = '';
  @Input({ required: true }) emptyTitle = '';
  @Input({ required: true }) emptyDescription = '';
  @Input({ required: true }) errorTitle = '';
  @Input({ required: true }) errorDescription = '';
  @Input({ required: true }) openListLabel = '';
  @Input({ required: true }) urgentLabel = '';
  @Input({ required: true }) imminentLabel = '';

  @Output() openList = new EventEmitter<void>();

  constructor(protected readonly i18n: I18nService) {}

  protected statusLabel(item: HomePendingRequestItem): string {
    return this.i18n.t(getLeaveRequestStatusLabelKey(item.status));
  }

  protected statusTone(item: HomePendingRequestItem) {
    return getLeaveRequestStatusTone(item.status);
  }

  protected periodLabel(item: HomePendingRequestItem): string {
    return `${this.formatDate(item.startDate)} - ${this.formatDate(item.endDate ?? item.startDate)}`;
  }

  protected trackItem(_index: number, item: HomePendingRequestItem): string {
    return item.id;
  }

  private formatDate(value: string): string {
    return new Intl.DateTimeFormat(this.i18n.language()).format(new Date(`${value}T00:00:00`));
  }
}
