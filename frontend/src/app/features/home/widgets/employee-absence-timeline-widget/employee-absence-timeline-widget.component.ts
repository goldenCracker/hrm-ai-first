import { Component, EventEmitter, Input, Output } from '@angular/core';

import { AppButtonComponent } from '../../../../shared/components/button/app-button.component';
import { DashboardCardComponent } from '../../components/dashboard-card/dashboard-card.component';
import { DashboardEmptyStateComponent } from '../../components/dashboard-empty-state/dashboard-empty-state.component';
import { DashboardSkeletonComponent } from '../../components/dashboard-skeleton/dashboard-skeleton.component';
import { TimelineListComponent } from '../../components/timeline-list/timeline-list.component';
import { HomeEmployeeTimelineResponse } from '../../home.models';

@Component({
  selector: 'app-employee-absence-timeline-widget',
  imports: [
    AppButtonComponent,
    DashboardCardComponent,
    DashboardEmptyStateComponent,
    DashboardSkeletonComponent,
    TimelineListComponent
  ],
  templateUrl: './employee-absence-timeline-widget.component.html',
  styleUrl: './employee-absence-timeline-widget.component.scss'
})
export class EmployeeAbsenceTimelineWidgetComponent {
  @Input() timeline: HomeEmployeeTimelineResponse | null = null;
  @Input() loading = false;
  @Input() error = false;
  @Input() canCreateRequest = false;
  @Input({ required: true }) title = '';
  @Input() subtitle: string | null = null;
  @Input({ required: true }) loadingLabel = '';
  @Input({ required: true }) emptyTitle = '';
  @Input({ required: true }) emptyDescription = '';
  @Input({ required: true }) errorTitle = '';
  @Input({ required: true }) errorDescription = '';
  @Input({ required: true }) retryLabel = '';
  @Input({ required: true }) createLabel = '';
  @Input({ required: true }) viewAllLabel = '';

  @Output() createRequest = new EventEmitter<void>();
  @Output() viewAll = new EventEmitter<void>();
  @Output() retry = new EventEmitter<void>();
}
