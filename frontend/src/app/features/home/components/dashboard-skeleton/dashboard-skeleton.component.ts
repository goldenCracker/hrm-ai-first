import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-dashboard-skeleton',
  templateUrl: './dashboard-skeleton.component.html',
  styleUrl: './dashboard-skeleton.component.scss'
})
export class DashboardSkeletonComponent {
  @Input() label = '';
  @Input() rows = 3;

  protected readonly rowIndexes = Array.from({ length: 6 }, (_, index) => index);
}
