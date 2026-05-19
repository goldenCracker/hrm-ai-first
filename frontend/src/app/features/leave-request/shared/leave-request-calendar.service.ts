import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { NonWorkingDaysResponse } from './leave-request-non-working-days.models';

@Injectable({ providedIn: 'root' })
export class LeaveRequestCalendarService {
  private readonly http = inject(HttpClient);

  getNonWorkingDays(
    startDate: string,
    endDate: string,
    companyProfileId: string
  ): Observable<NonWorkingDaysResponse> {
    const params = new HttpParams()
      .set('startDate', startDate)
      .set('endDate', endDate)
      .set('companyProfileId', companyProfileId);

    return this.http.get<NonWorkingDaysResponse>('/api/core-hr/calendars/non-working-days', { params });
  }
}
