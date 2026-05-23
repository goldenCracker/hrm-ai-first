import { LanguageCode } from './i18n.models';

export interface LocalizedLabelValue {
  readonly code?: string | null;
  readonly name?: string | null;
  readonly nameIt?: string | null;
  readonly nameFr?: string | null;
  readonly nameEn?: string | null;
}

export function resolveLocalizedLabel(value: LocalizedLabelValue | null | undefined, language: LanguageCode): string {
  if (!value) {
    return '';
  }

  const localizedCandidate = resolveByLanguage(value, language);
  if (localizedCandidate) {
    return localizedCandidate;
  }

  const defaultName = normalize(value.name);
  if (defaultName) {
    return defaultName;
  }

  return normalize(value.code) ?? '';
}

function resolveByLanguage(value: LocalizedLabelValue, language: LanguageCode): string | null {
  switch (language) {
    case 'it':
      return normalize(value.nameIt);
    case 'fr':
      return normalize(value.nameFr);
    case 'en':
      return normalize(value.nameEn);
    default:
      return null;
  }
}

function normalize(value: string | null | undefined): string | null {
  const trimmed = value?.trim();
  return trimmed ? trimmed : null;
}
