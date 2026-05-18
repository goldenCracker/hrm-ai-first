import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';

import { LookupOption, LookupPage, LookupQuery } from '../../shared/lookup/lookup.models';
import {
  MyLeaveRequest,
  MyLeaveRequestCreateRequest,
  MyLeaveRequestUpdateRequest,
  TenantMasterDataPageResponse,
  toLeaveRequestTypeLookupOption
} from './my-leave-requests.models';

@Injectable({ providedIn: 'root' })
export class MyLeaveRequestsService {
  private readonly http = inject(HttpClient);

  findMyLeaveRequests(): Observable<readonly MyLeaveRequest[]> {
    return this.http.get<readonly MyLeaveRequest[]>('/api/my/leave-requests');
  }

  findMyLeaveRequestById(leaveRequestId: string): Observable<MyLeaveRequest> {
    return this.http.get<MyLeaveRequest>(`/api/my/leave-requests/${leaveRequestId}`);
  }

  createLeaveRequest(payload: MyLeaveRequestCreateRequest): Observable<MyLeaveRequest> {
    return this.http.post<MyLeaveRequest>('/api/my/leave-requests', payload);
  }

  updateLeaveRequest(
    leaveRequestId: string,
    payload: MyLeaveRequestUpdateRequest
  ): Observable<MyLeaveRequest> {
    return this.http.put<MyLeaveRequest>(`/api/my/leave-requests/${leaveRequestId}`, payload);
  }

  submitLeaveRequest(leaveRequestId: string): Observable<MyLeaveRequest> {
    return this.http.post<MyLeaveRequest>(`/api/my/leave-requests/${leaveRequestId}/submit`, null);
  }

  cancelLeaveRequest(leaveRequestId: string): Observable<MyLeaveRequest> {
    return this.http.post<MyLeaveRequest>(`/api/my/leave-requests/${leaveRequestId}/cancel`, null);
  }

  findLeaveRequestTypeLookups(
    query: LookupQuery,
    tenantId: string | null
  ): Observable<LookupPage<LookupOption>> {
    let params = new HttpParams()
      .set('page', String(query.page))
      .set('size', String(query.size));

    if (query.search?.trim()) {
      params = params.set('search', query.search.trim());
    }

    return this.http.get<TenantMasterDataPageResponse>('/api/master-data/hr-business/leave-request-types', { params })
      .pipe(
        map((page) => {
          const content = page.content
            .filter((item) => item.active === true)
            .filter((item) => !tenantId || item.tenantId === tenantId)
            .map(toLeaveRequestTypeLookupOption);

          return {
            ...page,
            content,
            totalElements: content.length
          };
        })
      );
  }
}
