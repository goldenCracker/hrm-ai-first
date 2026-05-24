import { Component, Input } from '@angular/core';

import { AppStatusBadgeComponent } from '../../../../shared/components/status-badge/app-status-badge.component';
import {
  getLeaveRequestStatusLabelKey,
  getLeaveRequestStatusTone
} from '../../../leave-request/shared/leave-request-status-badge.config';
import { getHalfDayPeriodLabelKey } from '../../../leave-request/shared/leave-request-duration-mode';
import { I18nService } from '../../../../core/i18n/i18n.service';
import { HomeTimelineItem } from '../../home.models';

interface TimelineGroup {
  readonly key: string;
  readonly label: string;
  readonly items: readonly HomeTimelineItem[];
}

@Component({
  selector: 'app-timeline-list',
  imports: [AppStatusBadgeComponent],
  templateUrl: './timeline-list.component.html',
  styleUrl: './timeline-list.component.scss'
})
export class TimelineListComponent {
  @Input({ required: true }) set items(value: readonly HomeTimelineItem[] | null) {
    this.timelineItems = value ?? [];
  }

  protected timelineItems: readonly HomeTimelineItem[] = [];

  protected groups(): readonly TimelineGroup[] {
    const groupMap = new Map<string, HomeTimelineItem[]>();
    for (const item of this.timelineItems) {
      const key = item.monthGroupKey ?? monthGroupKey(item.startDate);
      const items = groupMap.get(key) ?? [];
      items.push(item);
      groupMap.set(key, items);
    }

    return Array.from(groupMap.entries()).map(([key, items]) => ({
      key,
      label: this.monthLabel(key),
      items
    }));
  }

  constructor(protected readonly i18n: I18nService) {}

  protected statusLabel(item: HomeTimelineItem): string {
    return this.i18n.t(getLeaveRequestStatusLabelKey(item.status));
  }

  protected statusTone(item: HomeTimelineItem) {
    return getLeaveRequestStatusTone(item.status);
  }

  protected monthAbbr(date: string): string {
    return new Intl.DateTimeFormat(this.i18n.language(), { month: 'short' })
      .format(new Date(`${date}T00:00:00`))
      .replace(/\./g, '');
  }

  protected dayNumber(date: string): string {
    return new Intl.DateTimeFormat(this.i18n.language(), { day: 'numeric' })
      .format(new Date(`${date}T00:00:00`));
  }

  protected periodLabel(item: HomeTimelineItem): string {
    const end = item.endDate ?? item.startDate;
    if (item.durationMode !== 'HALF_DAY' && end !== item.startDate) {
      return `${this.formatDate(item.startDate)} – ${this.formatDate(end)}`;
    }
    return this.formatDate(item.startDate);
  }

  protected durationLabel(item: HomeTimelineItem): string {
    if (item.durationMode === 'HOURLY' && item.durationHours != null && String(item.durationHours).trim() !== '') {
      const hours = Number(item.durationHours);
      return `${item.durationHours} ${this.i18n.t(hours === 1 ? 'myLeaveRequests.values.hour' : 'myLeaveRequests.values.hours')}`;
    }

    if (item.durationMode === 'HALF_DAY') {
      return item.halfDayPeriod
        ? `0.5 ${this.i18n.t(getHalfDayPeriodLabelKey(item.halfDayPeriod))}`
        : '0.5';
    }

    if (item.durationDays == null || String(item.durationDays).trim() === '') {
      return this.i18n.t('myLeaveRequests.values.notAvailable');
    }

    const days = Number(item.durationDays);
    return `${item.durationDays} ${this.i18n.t(days === 1 ? 'myLeaveRequests.values.day' : 'myLeaveRequests.values.days')}`;
  }

  protected trackGroup(_index: number, group: TimelineGroup): string {
    return group.key;
  }

  protected trackItem(_index: number, item: HomeTimelineItem): string {
    return item.id;
  }

  private formatDate(value: string): string {
    return new Intl.DateTimeFormat(this.i18n.language(), {
      day: '2-digit',
      month: 'long',
      year: 'numeric'
    }).format(new Date(`${value}T00:00:00`));
  }

  private monthLabel(key: string): string {
    const [year, month] = key.split('-').map(Number);
    if (!year || !month) {
      return key;
    }

    return new Intl.DateTimeFormat(this.i18n.language(), {
      month: 'long',
      year: 'numeric'
    }).format(new Date(year, month - 1, 1));
  }
}

function monthGroupKey(value: string): string {
  return value.slice(0, 7);
}
