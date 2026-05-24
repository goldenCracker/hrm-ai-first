import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import {
  HomeAdminAbsencePlanningResponse,
  HomeAdminMonthlySummaryResponse,
  HomeAdminPendingRequestsResponse,
  HomeEmployeeSummaryResponse,
  HomeEmployeeTimelineResponse
} from './home.models';

@Injectable({ providedIn: 'root' })
export class HomeService {
  private readonly http = inject(HttpClient);

  findEmployeeTimeline(): Observable<HomeEmployeeTimelineResponse> {
    return this.http.get<HomeEmployeeTimelineResponse>('/api/home/employee/timeline');
  }

  findEmployeeSummary(): Observable<HomeEmployeeSummaryResponse> {
    return this.http.get<HomeEmployeeSummaryResponse>('/api/home/employee/summary');
  }

  findAdminPendingRequests(): Observable<HomeAdminPendingRequestsResponse> {
    return this.http.get<HomeAdminPendingRequestsResponse>('/api/home/admin/pending-requests');
  }

  findAdminAbsencePlanning(): Observable<HomeAdminAbsencePlanningResponse> {
    return this.http.get<HomeAdminAbsencePlanningResponse>('/api/home/admin/absence-planning');
  }

  findAdminMonthlySummary(): Observable<HomeAdminMonthlySummaryResponse> {
    return this.http.get<HomeAdminMonthlySummaryResponse>('/api/home/admin/monthly-summary');
  }
}
