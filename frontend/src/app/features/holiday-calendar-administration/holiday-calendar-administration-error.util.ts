import { HttpErrorResponse } from '@angular/common/http';

import { resolveApiErrorMessage, ApiErrorMessageOptions } from '../../core/i18n/api-error-message.util';
import { I18nKey } from '../../core/i18n/i18n.messages';
import { I18nService } from '../../core/i18n/i18n.service';

const BACKEND_MESSAGE_TO_KEY: Readonly<Record<string, I18nKey>> = {
  'Another holiday calendar already exists for the same scope, country and year': 'holidayCalendar.errors.duplicate',
  'Holiday calendar country must match the selected company profile country': 'holidayCalendar.errors.companyProfileCountryMismatch',
  'Holiday calendar cannot be activated because its country no longer matches the selected company profile country':
    'holidayCalendar.errors.activationCountryMismatch',
  'The selected company profile must have a country before assigning a company-profile holiday calendar':
    'holidayCalendar.errors.companyProfileCountryMissing'
};

export function resolveHolidayCalendarAdministrationApiErrorMessage(
  i18n: I18nService,
  error: unknown,
  options: ApiErrorMessageOptions
): string {
  const backendMessage = readBackendMessage(error);
  const backendKey = backendMessage ? BACKEND_MESSAGE_TO_KEY[backendMessage] : undefined;
  if (backendKey) {
    return i18n.t(backendKey);
  }

  return resolveApiErrorMessage(i18n, error, options);
}

function readBackendMessage(error: unknown): string | null {
  if (!(error instanceof HttpErrorResponse)) {
    return null;
  }

  const message = (error.error as { message?: unknown } | null)?.message;
  return typeof message === 'string' && message.trim().length > 0 ? message.trim() : null;
}
