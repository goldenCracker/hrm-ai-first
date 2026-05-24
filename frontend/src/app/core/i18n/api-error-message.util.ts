import { HttpErrorResponse } from '@angular/common/http';

import { I18nKey } from './i18n.messages';
import { I18nService } from './i18n.service';

export interface ApiErrorMessageOptions {
  readonly fallbackKey: I18nKey;
  readonly statusKeys?: Partial<Record<number, I18nKey>>;
  readonly codeKeys?: Partial<Record<string, I18nKey>>;
}

export function resolveApiErrorMessage(
  i18n: I18nService,
  error: unknown,
  options: ApiErrorMessageOptions
): string {
  const status = readApiErrorStatus(error);
  const code = readApiErrorCode(error);
  const codeKey = code ? options.codeKeys?.[code] : undefined;
  if (codeKey) {
    return i18n.t(codeKey);
  }
  const statusKey = status ? options.statusKeys?.[status] : undefined;
  return i18n.t(statusKey ?? options.fallbackKey);
}

function readApiErrorStatus(error: unknown): number | null {
  if (error instanceof HttpErrorResponse) {
    return error.status;
  }

  const status = Number((error as { status?: unknown })?.status ?? 0);
  return Number.isFinite(status) && status > 0 ? status : null;
}

function readApiErrorCode(error: unknown): string | null {
  if (error instanceof HttpErrorResponse) {
    const code = String((error.error as { code?: unknown } | null)?.code ?? '').trim();
    return code || null;
  }

  const code = String((error as { code?: unknown })?.code ?? '').trim();
  return code || null;
}
