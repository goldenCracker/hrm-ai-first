import { Component, inject } from '@angular/core';
import { Router } from '@angular/router';

import { I18nService } from '../../core/i18n/i18n.service';
import { AppButtonComponent } from '../../shared/components/button/app-button.component';

@Component({
  selector: 'app-access-denied',
  imports: [AppButtonComponent],
  templateUrl: './access-denied.component.html',
  styleUrl: './access-denied.component.scss'
})
export class AccessDeniedComponent {
  private readonly router = inject(Router);
  protected readonly i18n = inject(I18nService);

  protected goHome(): void {
    void this.router.navigateByUrl('/');
  }
}
