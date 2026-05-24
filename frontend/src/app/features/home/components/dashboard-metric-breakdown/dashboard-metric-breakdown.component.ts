import { Component, Input } from '@angular/core';

import { HomeMetricBreakdownItem } from '../../home.models';

@Component({
  selector: 'app-dashboard-metric-breakdown',
  templateUrl: './dashboard-metric-breakdown.component.html',
  styleUrl: './dashboard-metric-breakdown.component.scss'
})
export class DashboardMetricBreakdownComponent {
  @Input({ required: true }) items: readonly HomeMetricBreakdownItem[] = [];

  protected trackItem(_index: number, item: HomeMetricBreakdownItem): string {
    return item.id;
  }
}
