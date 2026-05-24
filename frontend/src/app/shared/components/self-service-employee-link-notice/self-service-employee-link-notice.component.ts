import { Component, EventEmitter, Input, Output } from '@angular/core';

import { AppButtonComponent } from '../button/app-button.component';

@Component({
  selector: 'app-self-service-employee-link-notice',
  imports: [AppButtonComponent],
  templateUrl: './self-service-employee-link-notice.component.html',
  styleUrl: './self-service-employee-link-notice.component.scss'
})
export class SelfServiceEmployeeLinkNoticeComponent {
  @Input({ required: true }) title = '';
  @Input({ required: true }) description = '';
  @Input({ required: true }) actionLabel = '';
  @Input() iconClass = 'ki-filled ki-profile-circle';

  @Output() retryPressed = new EventEmitter<MouseEvent>();

  protected showAction(): boolean {
    return this.actionLabel.trim().length > 0;
  }

  protected emitRetry(event: MouseEvent): void {
    this.retryPressed.emit(event);
  }
}
