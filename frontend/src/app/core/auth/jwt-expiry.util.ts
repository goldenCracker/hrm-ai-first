interface JwtPayload {
  exp?: unknown;
}

export function readJwtExpirationTimeMs(token: string | null | undefined): number | null {
  if (!token) {
    return null;
  }

  const segments = token.split('.');
  if (segments.length < 2) {
    return null;
  }

  const payloadJson = decodeBase64Url(segments[1]);
  if (!payloadJson) {
    return null;
  }

  try {
    const payload = JSON.parse(payloadJson) as JwtPayload;
    return normalizeExpToMs(payload.exp);
  } catch {
    return null;
  }
}

export function isJwtExpired(token: string | null | undefined, nowMs = Date.now()): boolean {
  const expirationTimeMs = readJwtExpirationTimeMs(token);
  return expirationTimeMs === null || expirationTimeMs <= nowMs;
}

function normalizeExpToMs(exp: unknown): number | null {
  if (typeof exp !== 'number' || !Number.isFinite(exp)) {
    return null;
  }

  return Math.trunc(exp * 1000);
}

function decodeBase64Url(value: string): string | null {
  if (typeof globalThis.atob !== 'function') {
    return null;
  }

  const normalizedValue = value.replace(/-/g, '+').replace(/_/g, '/');
  const remainder = normalizedValue.length % 4;
  const paddedValue = remainder === 0
    ? normalizedValue
    : normalizedValue + '='.repeat(4 - remainder);

  try {
    return globalThis.atob(paddedValue);
  } catch {
    return null;
  }
}
