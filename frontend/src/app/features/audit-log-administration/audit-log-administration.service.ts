import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import {
  AuditLogAdministrationQuery,
  AuditLogListItemResponse,
  AuditLogPageResponse
} from './audit-log-administration.models';

@Injectable({ providedIn: 'root' })
export class AuditLogAdministrationService {
  private readonly http = inject(HttpClient);

  findAuditLogs(query: AuditLogAdministrationQuery): Observable<AuditLogPageResponse<AuditLogListItemResponse>> {
    let params = new HttpParams()
      .set('page', String(query.page))
      .set('size', String(query.size));

    if (query.tenantId?.trim()) {
      params = params.set('tenantId', query.tenantId.trim());
    }
    if (query.from) {
      params = params.set('from', query.from);
    }
    if (query.to) {
      params = params.set('to', query.to);
    }
    if (query.actionType?.trim()) {
      params = params.set('actionType', query.actionType.trim());
    }
    if (query.entityType?.trim()) {
      params = params.set('entityType', query.entityType.trim());
    }
    if (query.entityId?.trim()) {
      params = params.set('entityId', query.entityId.trim());
    }
    if (query.actorUserId?.trim()) {
      params = params.set('actorUserId', query.actorUserId.trim());
    }

    return this.http.get<AuditLogPageResponse<AuditLogListItemResponse>>('/api/admin/audit-logs', { params });
  }
}
