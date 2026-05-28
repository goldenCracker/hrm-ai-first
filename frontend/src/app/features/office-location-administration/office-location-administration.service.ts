import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import {
  OfficeLocationAdministrationCreateRequest,
  OfficeLocationAdministrationDetail,
  OfficeLocationAdministrationFormOptions,
  OfficeLocationAdministrationListItem,
  OfficeLocationAdministrationPage,
  OfficeLocationAdministrationQuery,
  OfficeLocationAdministrationUpdateRequest
} from './office-location-administration.models';

@Injectable({ providedIn: 'root' })
export class OfficeLocationAdministrationService {
  private readonly http = inject(HttpClient);

  findOfficeLocations(
    tenantId: string | null,
    query: OfficeLocationAdministrationQuery
  ): Observable<OfficeLocationAdministrationPage<OfficeLocationAdministrationListItem>> {
    let params = new HttpParams()
      .set('page', String(query.page))
      .set('size', String(query.size));

    if (tenantId) {
      params = params.set('tenantId', tenantId);
    }
    if (query.search?.trim()) {
      params = params.set('search', query.search.trim());
    }
    if (query.companyProfileId?.trim()) {
      params = params.set('companyProfileId', query.companyProfileId.trim());
    }
    if (query.officeLocationTypeId?.trim()) {
      params = params.set('officeLocationTypeId', query.officeLocationTypeId.trim());
    }
    if (query.active !== undefined) {
      params = params.set('active', String(query.active));
    }

    return this.http.get<OfficeLocationAdministrationPage<OfficeLocationAdministrationListItem>>(
      '/api/admin/office-locations',
      { params }
    );
  }

  findFormOptions(): Observable<OfficeLocationAdministrationFormOptions> {
    return this.http.get<OfficeLocationAdministrationFormOptions>('/api/admin/office-locations/form-options');
  }

  findOfficeLocationById(officeLocationId: string): Observable<OfficeLocationAdministrationDetail> {
    return this.http.get<OfficeLocationAdministrationDetail>(`/api/admin/office-locations/${officeLocationId}`);
  }

  createOfficeLocation(payload: OfficeLocationAdministrationCreateRequest): Observable<OfficeLocationAdministrationDetail> {
    return this.http.post<OfficeLocationAdministrationDetail>('/api/admin/office-locations', payload);
  }

  updateOfficeLocation(
    officeLocationId: string,
    payload: OfficeLocationAdministrationUpdateRequest
  ): Observable<OfficeLocationAdministrationDetail> {
    return this.http.put<OfficeLocationAdministrationDetail>(`/api/admin/office-locations/${officeLocationId}`, payload);
  }

  activateOfficeLocation(officeLocationId: string): Observable<OfficeLocationAdministrationDetail> {
    return this.http.post<OfficeLocationAdministrationDetail>(`/api/admin/office-locations/${officeLocationId}/activate`, {});
  }

  deactivateOfficeLocation(officeLocationId: string): Observable<OfficeLocationAdministrationDetail> {
    return this.http.post<OfficeLocationAdministrationDetail>(`/api/admin/office-locations/${officeLocationId}/deactivate`, {});
  }

  deleteOfficeLocation(officeLocationId: string): Observable<void> {
    return this.http.delete<void>(`/api/admin/office-locations/${officeLocationId}`);
  }
}
