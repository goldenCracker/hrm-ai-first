import { TestBed } from '@angular/core/testing';
import { GuardResult, MaybeAsync, Router, UrlTree, provideRouter } from '@angular/router';
import { firstValueFrom, isObservable, of, throwError } from 'rxjs';

import { authGuard, loginRedirectGuard } from './auth.guard';
import { AuthService } from './auth.service';

describe('authGuard', () => {
  let authService: {
    getAccessToken: ReturnType<typeof vi.fn>;
    hasToken: ReturnType<typeof vi.fn>;
    loadAuthenticatedUser: ReturnType<typeof vi.fn>;
    forceLogoutForExpiredSession: ReturnType<typeof vi.fn>;
  };

  beforeEach(async () => {
    authService = {
      getAccessToken: vi.fn(),
      hasToken: vi.fn(),
      loadAuthenticatedUser: vi.fn(),
      forceLogoutForExpiredSession: vi.fn()
    };

    await TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        {
          provide: AuthService,
          useValue: authService
        }
      ]
    }).compileComponents();
  });

  afterEach(() => {
    TestBed.resetTestingModule();
  });

  it('redirects to login with returnUrl when no stored token exists', async () => {
    authService.getAccessToken.mockReturnValue(null);

    const result = await resolveGuardResult(authGuard, '/admin/users');
    const router = TestBed.inject(Router);

    expect(result instanceof UrlTree).toBe(true);
    expect(router.serializeUrl(result as UrlTree)).toBe('/login?returnUrl=%2Fadmin%2Fusers');
  });

  it('forces logout when a stored token exists but is expired or invalid', async () => {
    authService.getAccessToken.mockReturnValue('stored-token');
    authService.hasToken.mockReturnValue(false);

    const result = await resolveGuardResult(authGuard, '/admin/users');

    expect(result).toBe(false);
    expect(authService.forceLogoutForExpiredSession).toHaveBeenCalledTimes(1);
  });

  it('allows navigation when the token is valid and user loading succeeds', async () => {
    authService.getAccessToken.mockReturnValue('stored-token');
    authService.hasToken.mockReturnValue(true);
    authService.loadAuthenticatedUser.mockReturnValue(of({
      id: 'user-id',
      tenantId: 'tenant-id',
      email: 'user@example.com',
      userType: 'TENANT_ADMIN'
    }));

    const result = await resolveGuardResult(authGuard, '/admin/users');

    expect(result).toBe(true);
  });

  it('redirects to login after load failure when the token was already cleared', async () => {
    authService.getAccessToken
      .mockReturnValueOnce('stored-token')
      .mockReturnValueOnce(null);
    authService.hasToken.mockReturnValue(true);
    authService.loadAuthenticatedUser.mockReturnValue(throwError(() => new Error('401')));

    const result = await resolveGuardResult(authGuard, '/admin/users');
    const router = TestBed.inject(Router);

    expect(result instanceof UrlTree).toBe(true);
    expect(router.serializeUrl(result as UrlTree)).toBe('/login');
    expect(authService.forceLogoutForExpiredSession).not.toHaveBeenCalled();
  });
});

describe('loginRedirectGuard', () => {
  let authService: {
    getAccessToken: ReturnType<typeof vi.fn>;
    hasToken: ReturnType<typeof vi.fn>;
    forceLogoutForExpiredSession: ReturnType<typeof vi.fn>;
  };

  beforeEach(async () => {
    authService = {
      getAccessToken: vi.fn(),
      hasToken: vi.fn(),
      forceLogoutForExpiredSession: vi.fn()
    };

    await TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        {
          provide: AuthService,
          useValue: authService
        }
      ]
    }).compileComponents();
  });

  afterEach(() => {
    TestBed.resetTestingModule();
  });

  it('allows access to login when no token is stored', async () => {
    authService.getAccessToken.mockReturnValue(null);

    const result = await resolveSimpleGuardResult(loginRedirectGuard);

    expect(result).toBe(true);
  });

  it('forces logout when a stored token is expired or invalid', async () => {
    authService.getAccessToken.mockReturnValue('stored-token');
    authService.hasToken.mockReturnValue(false);

    const result = await resolveSimpleGuardResult(loginRedirectGuard);

    expect(result).toBe(false);
    expect(authService.forceLogoutForExpiredSession).toHaveBeenCalledTimes(1);
  });

  it('redirects to home when a valid token exists', async () => {
    authService.getAccessToken.mockReturnValue('stored-token');
    authService.hasToken.mockReturnValue(true);

    const result = await resolveSimpleGuardResult(loginRedirectGuard);
    const router = TestBed.inject(Router);

    expect(result instanceof UrlTree).toBe(true);
    expect(router.serializeUrl(result as UrlTree)).toBe('/');
  });
});

async function resolveGuardResult(
  guard: typeof authGuard,
  url: string
): Promise<GuardResult> {
  const result = TestBed.runInInjectionContext(
    () => guard({} as never, { url } as never)
  );

  return unwrapGuardResult(result);
}

async function resolveSimpleGuardResult(
  guard: typeof loginRedirectGuard
): Promise<GuardResult> {
  const result = TestBed.runInInjectionContext(
    () => guard({} as never, {} as never)
  );

  return unwrapGuardResult(result);
}

async function unwrapGuardResult(result: MaybeAsync<GuardResult>): Promise<GuardResult> {
  if (isObservable(result)) {
    return firstValueFrom(result);
  }

  return await Promise.resolve(result);
}
