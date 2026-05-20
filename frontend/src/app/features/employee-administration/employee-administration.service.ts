import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import {
  EmployeeAdministrationCreateRequest,
  EmployeeAdministrationDetail,
  EmployeeAdministrationFormOptions,
  EmployeeAdministrationListItem,
  EmployeeAdministrationUpdateRequest
} from './employee-administration.models';

@Injectable({ providedIn: 'root' })
export class EmployeeAdministrationService {
  private readonly http = inject(HttpClient);

  findEmployees(): Observable<readonly EmployeeAdministrationListItem[]> {
    return this.http.get<readonly EmployeeAdministrationListItem[]>('/api/core-hr/employees');
  }

  findEmployeeById(employeeId: string): Observable<EmployeeAdministrationDetail> {
    return this.http.get<EmployeeAdministrationDetail>(`/api/core-hr/employees/${employeeId}`);
  }

  findFormOptions(): Observable<EmployeeAdministrationFormOptions> {
    return this.http.get<EmployeeAdministrationFormOptions>('/api/admin/employees/form-options');
  }

  createEmployee(payload: EmployeeAdministrationCreateRequest): Observable<EmployeeAdministrationDetail> {
    return this.http.post<EmployeeAdministrationDetail>('/api/admin/employees', payload);
  }

  updateEmployee(employeeId: string, payload: EmployeeAdministrationUpdateRequest): Observable<EmployeeAdministrationDetail> {
    return this.http.put<EmployeeAdministrationDetail>(`/api/admin/employees/${employeeId}`, payload);
  }

  deleteEmployee(employeeId: string): Observable<void> {
    return this.http.delete<void>(`/api/admin/employees/${employeeId}`);
  }
}
