import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import {
  SmtpConfigurationAdministrationCreateRequest,
  SmtpConfigurationAdministrationDetail,
  SmtpConfigurationAdministrationListItem,
  SmtpConfigurationAdministrationPage,
  SmtpConfigurationAdministrationQuery,
  SmtpConfigurationAdministrationReference,
  SmtpConfigurationAdministrationTestEmailRequest,
  SmtpConfigurationAdministrationUpdateRequest
} from './smtp-configuration-administration.models';

@Injectable({ providedIn: 'root' })
export class SmtpConfigurationAdministrationService {
  private readonly http = inject(HttpClient);

  findSmtpConfigurations(
    tenantId: string | null,
    query: SmtpConfigurationAdministrationQuery
  ): Observable<SmtpConfigurationAdministrationPage<SmtpConfigurationAdministrationListItem>> {
    let params = new HttpParams()
      .set('page', String(query.page))
      .set('size', String(query.size));

    if (tenantId) {
      params = params.set('tenantId', tenantId);
    }

    if (query.search?.trim()) {
      params = params.set('search', query.search.trim());
    }

    if (query.active !== undefined) {
      params = params.set('active', String(query.active));
    }

    return this.http.get<SmtpConfigurationAdministrationPage<SmtpConfigurationAdministrationListItem>>(
      '/api/admin/smtp-configurations',
      { params }
    );
  }

  findSmtpConfigurationById(smtpConfigurationId: string): Observable<SmtpConfigurationAdministrationDetail> {
    return this.http.get<SmtpConfigurationAdministrationDetail>(`/api/admin/smtp-configurations/${smtpConfigurationId}`);
  }

  createSmtpConfiguration(
    payload: SmtpConfigurationAdministrationCreateRequest
  ): Observable<SmtpConfigurationAdministrationDetail> {
    return this.http.post<SmtpConfigurationAdministrationDetail>('/api/admin/smtp-configurations', payload);
  }

  updateSmtpConfiguration(
    smtpConfigurationId: string,
    payload: SmtpConfigurationAdministrationUpdateRequest
  ): Observable<SmtpConfigurationAdministrationDetail> {
    return this.http.put<SmtpConfigurationAdministrationDetail>(
      `/api/admin/smtp-configurations/${smtpConfigurationId}`,
      payload
    );
  }

  activateSmtpConfiguration(smtpConfigurationId: string): Observable<SmtpConfigurationAdministrationDetail> {
    return this.http.post<SmtpConfigurationAdministrationDetail>(
      `/api/admin/smtp-configurations/${smtpConfigurationId}/activate`,
      {}
    );
  }

  deactivateSmtpConfiguration(smtpConfigurationId: string): Observable<SmtpConfigurationAdministrationDetail> {
    return this.http.post<SmtpConfigurationAdministrationDetail>(
      `/api/admin/smtp-configurations/${smtpConfigurationId}/deactivate`,
      {}
    );
  }

  deleteSmtpConfiguration(smtpConfigurationId: string): Observable<void> {
    return this.http.delete<void>(`/api/admin/smtp-configurations/${smtpConfigurationId}`);
  }

  sendTestEmail(
    smtpConfigurationId: string,
    payload: SmtpConfigurationAdministrationTestEmailRequest
  ): Observable<void> {
    return this.http.post<void>(`/api/admin/smtp-configurations/${smtpConfigurationId}/test-email`, payload);
  }

  findSmtpEncryptionTypes(
  ): Observable<readonly SmtpConfigurationAdministrationReference[]> {
    return this.http.get<readonly SmtpConfigurationAdministrationReference[]>(
      '/api/admin/smtp-configurations/encryption-types'
    );
  }
}
