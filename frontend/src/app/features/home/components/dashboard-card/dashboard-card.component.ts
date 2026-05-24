import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-dashboard-card',
  templateUrl: './dashboard-card.component.html',
  styleUrl: './dashboard-card.component.scss'
})
export class DashboardCardComponent {
  @Input({ required: true }) title = '';
  @Input() subtitle: string | null = null;
  @Input() icon: string | null = null;
  @Input() headingId = `dashboard-card-${Math.random().toString(36).slice(2)}`;
}
