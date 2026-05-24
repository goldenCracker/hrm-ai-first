import { Component, EventEmitter, Input, Output } from '@angular/core';

import { AppButtonComponent } from '../../../../shared/components/button/app-button.component';

@Component({
  selector: 'app-dashboard-empty-state',
  imports: [AppButtonComponent],
  templateUrl: './dashboard-empty-state.component.html',
  styleUrl: './dashboard-empty-state.component.scss'
})
export class DashboardEmptyStateComponent {
  @Input({ required: true }) title = '';
  @Input() description: string | null = null;
  @Input() icon = 'ki-filled ki-information-2';
  @Input() actionLabel: string | null = null;
  @Input() actionIcon: string | null = null;
  @Input() tone: 'empty' | 'error' = 'empty';

  @Output() actionPressed = new EventEmitter<void>();
}
