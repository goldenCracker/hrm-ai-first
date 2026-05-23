import { HttpClient, HttpParams, HttpResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import {
  DocumentAdministrationDocumentListItem,
  DocumentAdministrationFormOptions,
  DocumentAdministrationPage,
  DocumentAdministrationQuery,
  DocumentAdministrationUpdateRequest,
  DocumentAdministrationUploadRequest
} from './document-administration.models';

@Injectable({ providedIn: 'root' })
export class DocumentAdministrationService {
  private readonly http = inject(HttpClient);

  findDocuments(tenantId: string | null, query: DocumentAdministrationQuery): Observable<DocumentAdministrationPage<DocumentAdministrationDocumentListItem>> {
    let params = new HttpParams()
      .set('page', String(query.page))
      .set('size', String(query.size));

    if (tenantId) {
      params = params.set('tenantId', tenantId);
    }
    if (query.search) {
      params = params.set('search', query.search);
    }
    if (query.employeeId) {
      params = params.set('employeeId', query.employeeId);
    }
    if (query.documentTypeId) {
      params = params.set('documentTypeId', query.documentTypeId);
    }
    if (query.status) {
      params = params.set('status', query.status);
    }
    if (query.employeeVisible !== undefined) {
      params = params.set('employeeVisible', String(query.employeeVisible));
    }
    if (query.downloadable !== undefined) {
      params = params.set('downloadable', String(query.downloadable));
    }
    if (query.periodYear !== undefined) {
      params = params.set('periodYear', String(query.periodYear));
    }
    if (query.periodMonth !== undefined) {
      params = params.set('periodMonth', String(query.periodMonth));
    }

    return this.http.get<DocumentAdministrationPage<DocumentAdministrationDocumentListItem>>('/api/admin/documents', { params });
  }

  findFormOptions(): Observable<DocumentAdministrationFormOptions> {
    return this.http.get<DocumentAdministrationFormOptions>('/api/admin/documents/form-options');
  }

  findDocument(documentId: string): Observable<DocumentAdministrationDocumentListItem> {
    return this.http.get<DocumentAdministrationDocumentListItem>(`/api/admin/documents/${documentId}`);
  }

  uploadDocument(request: DocumentAdministrationUploadRequest): Observable<DocumentAdministrationDocumentListItem> {
    const formData = new FormData();
    formData.append('file', request.file);
    formData.append('employeeId', request.employeeId);
    formData.append('documentTypeId', request.documentTypeId);

    if (request.title?.trim()) {
      formData.append('title', request.title.trim());
    }
    if (request.employeeVisible !== undefined && request.employeeVisible !== null) {
      formData.append('employeeVisible', String(request.employeeVisible));
    }
    if (request.downloadable !== undefined && request.downloadable !== null) {
      formData.append('downloadable', String(request.downloadable));
    }
    if (request.payrollDocumentTypeId) {
      formData.append('payrollDocumentTypeId', request.payrollDocumentTypeId);
    }
    if (request.periodYear !== undefined && request.periodYear !== null) {
      formData.append('periodYear', String(request.periodYear));
    }
    if (request.periodMonth !== undefined && request.periodMonth !== null) {
      formData.append('periodMonth', String(request.periodMonth));
    }

    return this.http.post<DocumentAdministrationDocumentListItem>('/api/admin/documents/upload', formData);
  }

  publishDocument(documentId: string): Observable<DocumentAdministrationDocumentListItem> {
    return this.http.put<DocumentAdministrationDocumentListItem>(`/api/admin/documents/${documentId}/publish`, {});
  }

  unpublishDocument(documentId: string): Observable<DocumentAdministrationDocumentListItem> {
    return this.http.put<DocumentAdministrationDocumentListItem>(`/api/admin/documents/${documentId}/unpublish`, {});
  }

  updateAccess(documentId: string, employeeVisible: boolean, downloadable: boolean): Observable<DocumentAdministrationDocumentListItem> {
    return this.http.patch<DocumentAdministrationDocumentListItem>(`/api/admin/documents/${documentId}/access`, {
      employeeVisible,
      downloadable
    });
  }

  updateDocument(documentId: string, request: DocumentAdministrationUpdateRequest): Observable<DocumentAdministrationDocumentListItem> {
    return this.http.put<DocumentAdministrationDocumentListItem>(`/api/admin/documents/${documentId}`, request);
  }

  downloadDocument(documentId: string): Observable<HttpResponse<Blob>> {
    return this.http.get(`/api/admin/documents/${documentId}/download`, {
      observe: 'response',
      responseType: 'blob'
    });
  }

  deleteDocument(documentId: string): Observable<void> {
    return this.http.delete<void>(`/api/admin/documents/${documentId}`);
  }
}
