import { ChangeDetectionStrategy, Component, Input } from '@angular/core';

import { StatusBadgeSize, StatusBadgeTone } from './status-badge.models';

@Component({
  selector: 'app-status-badge',
  standalone: true,
  templateUrl: './app-status-badge.component.html',
  styleUrl: './app-status-badge.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class AppStatusBadgeComponent {
  @Input({ required: true }) label = '';
  @Input() tone: StatusBadgeTone = 'neutral';
  @Input() size: StatusBadgeSize = 'sm';
  @Input() showDot = false;
}
