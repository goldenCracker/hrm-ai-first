import { HttpErrorResponse } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';

import { AuthenticatedUser } from '../../core/auth/auth.models';
import { AuthService } from '../../core/auth/auth.service';
import { AuditLogAdministrationComponent } from './audit-log-administration.component';
import { AuditLogAdministrationQuery } from './audit-log-administration.models';
import { AuditLogAdministrationService } from './audit-log-administration.service';

describe('AuditLogAdministrationComponent', () => {
  afterEach(() => {
    vi.restoreAllMocks();
    window.localStorage.removeItem('hrflow.language');
    TestBed.resetTestingModule();
  });

  it('renders audit logs as a read-only table for tenant callers', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService();
    const fixture = await createFixture(tenantUser(), service);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('Eventi audit');
    expect(compiled.textContent).toContain('LOGIN_SUCCESS - Accesso riuscito');
    expect(compiled.textContent).toContain('admin@example.com');
    expect(compiled.textContent).toContain('Tenant view');
    expect(compiled.querySelector('#auditLogTenantFilter')).toBeNull();
    expect(compiled.querySelector('.data-table-actions-header')).toBeNull();
    expect(service.findAuditLogs).toHaveBeenCalledWith(expect.objectContaining({
      page: 0,
      size: 20
    }));
    expect(service.findAuditLogs).toHaveBeenCalledWith(expect.not.objectContaining({
      tenantId: expect.any(String)
    }));
  });

  it('applies filters, pagination, and platform tenant filter', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService();
    const fixture = await createFixture(platformUser(), service);
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as AuditLogAdministrationComponentTestApi;
    expect(fixture.nativeElement.querySelector('#auditLogTenantFilter')).toBeTruthy();
    expect(service.findAuditLogs).toHaveBeenLastCalledWith(expect.objectContaining({
      page: 0,
      size: 20
    }));
    expect(service.findAuditLogs).toHaveBeenLastCalledWith(expect.not.objectContaining({
      tenantId: expect.any(String)
    }));

    component.updateTenantFilter('tenant-2');
    component.updateFromFilter('2026-05-01');
    component.updateToFilter('2026-05-26');
    component.updateActionTypeFilter('LOGIN_SUCCESS');
    component.updateEntityTypeFilter('USER_ACCOUNT');
    component.updateEntityIdFilter('11111111-1111-1111-1111-111111111111');
    component.updateActorUserIdFilter('22222222-2222-2222-2222-222222222222');
    component.goToPage(1);
    component.updatePageSize(50);
    fixture.detectChanges();

    expect(service.findAuditLogs).toHaveBeenLastCalledWith({
      page: 0,
      size: 50,
      tenantId: 'tenant-2',
      from: '2026-05-01',
      to: '2026-05-26',
      actionType: 'LOGIN_SUCCESS',
      entityType: 'USER_ACCOUNT',
      entityId: '11111111-1111-1111-1111-111111111111',
      actorUserId: '22222222-2222-2222-2222-222222222222'
    });
  });

  it('shows empty and error states', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const emptyFixture = await createFixture(tenantUser(), createService({
      findAuditLogs: vi.fn(() => of({
        content: [],
        page: 0,
        size: 20,
        totalElements: 0,
        totalPages: 0,
        first: true,
        last: true
      }))
    }));
    emptyFixture.detectChanges();
    expect(emptyFixture.nativeElement.textContent).toContain('Nessun evento audit disponibile');

    TestBed.resetTestingModule();
    window.localStorage.setItem('hrflow.language', 'it');
    const errorFixture = await createFixture(tenantUser(), createService({
      findAuditLogs: vi.fn(() => throwError(() => new HttpErrorResponse({ status: 500 })))
    }));
    errorFixture.detectChanges();
    expect(errorFixture.nativeElement.textContent).toContain('Impossibile caricare gli eventi audit');
  });
});

async function createFixture(
  user: AuthenticatedUser,
  service = createService()
) {
  await TestBed.configureTestingModule({
    imports: [AuditLogAdministrationComponent],
    providers: [
      {
        provide: AuthService,
        useValue: {
          loadAuthenticatedUser: () => of(user)
        }
      },
      { provide: AuditLogAdministrationService, useValue: service }
    ]
  }).compileComponents();

  return TestBed.createComponent(AuditLogAdministrationComponent);
}

function createService(overrides: Partial<AuditLogAdministrationServiceStub> = {}): AuditLogAdministrationServiceStub {
  return {
    findAuditLogs: vi.fn(() => of(createPage())),
    ...overrides
  };
}

function createPage() {
  return {
    content: [
      {
        id: 'audit-log-1',
        tenant: { id: 'tenant-1', code: 'TE001', name: 'Tenant One' },
        companyProfile: null,
        actor: { id: 'actor-1', code: 'admin@example.com', name: 'admin@example.com' },
        actionType: { id: 'action-1', code: 'LOGIN_SUCCESS', name: 'Accesso riuscito' },
        actingTenant: null,
        targetTenant: null,
        impersonationMode: null,
        entityType: 'USER_ACCOUNT',
        entityId: '11111111-1111-1111-1111-111111111111',
        entityDisplayName: 'Admin user',
        description: 'Accesso amministratore',
        createdAt: '2026-05-26T08:30:00Z',
        success: true,
        severityLevel: 'INFO'
      }
    ],
    page: 0,
    size: 20,
    totalElements: 1,
    totalPages: 1,
    first: true,
    last: true
  };
}

function tenantUser(): AuthenticatedUser {
  return {
    id: 'user-1',
    tenantId: 'tenant-1',
    email: 'tenant-admin@example.com',
    userType: 'TENANT_ADMIN',
    permissions: ['TENANT.PERMISSION.READ']
  };
}

function platformUser(): AuthenticatedUser {
  return {
    id: 'user-2',
    tenantId: 'platform-tenant',
    email: 'platform-admin@example.com',
    userType: 'PLATFORM_ADMIN',
    permissions: ['PLATFORM.PERMISSION.READ']
  };
}

interface AuditLogAdministrationServiceStub {
  findAuditLogs: ReturnType<typeof vi.fn<(_: AuditLogAdministrationQuery) => ReturnType<AuditLogAdministrationService['findAuditLogs']>>>;
}

interface AuditLogAdministrationComponentTestApi {
  updateTenantFilter(value: string): void;
  updateFromFilter(value: string): void;
  updateToFilter(value: string): void;
  updateActionTypeFilter(value: string): void;
  updateEntityTypeFilter(value: string): void;
  updateEntityIdFilter(value: string): void;
  updateActorUserIdFilter(value: string): void;
  goToPage(page: number): void;
  updatePageSize(size: number): void;
}
