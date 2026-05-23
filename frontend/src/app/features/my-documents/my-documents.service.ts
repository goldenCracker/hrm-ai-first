import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { MyDocument } from './my-documents.models';

@Injectable({ providedIn: 'root' })
export class MyDocumentsService {
  private readonly http = inject(HttpClient);

  findMyDocuments(): Observable<readonly MyDocument[]> {
    return this.http.get<readonly MyDocument[]>('/api/my/documents');
  }

  downloadMyDocument(documentId: string): Observable<Blob> {
    return this.http.get(`/api/my/documents/${documentId}/download`, {
      responseType: 'blob'
    });
  }
}
