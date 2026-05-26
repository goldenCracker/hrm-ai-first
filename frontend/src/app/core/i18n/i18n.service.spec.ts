import { TestBed } from '@angular/core/testing';

import { I18N_MESSAGES } from './i18n.messages';
import { I18nService } from './i18n.service';

const STORAGE_KEY = 'hrflow.language';

describe('I18nService', () => {
  afterEach(() => {
    window.localStorage.removeItem(STORAGE_KEY);
    setBrowserLanguages(['en-US', 'en'], 'en-US');
    document.documentElement.lang = 'it';
    TestBed.resetTestingModule();
  });

  it('uses a valid localStorage language before browser languages', () => {
    window.localStorage.setItem(STORAGE_KEY, 'en');
    setBrowserLanguages(['fr-FR', 'fr'], 'fr-FR');

    const service = createService();

    expect(service.language()).toBe('en');
    expect(document.documentElement.lang).toBe('en');
  });

  it('uses fr from browser fr-FR when localStorage is empty', () => {
    setBrowserLanguages(['fr-FR', 'fr', 'en-US', 'en'], 'fr-FR');

    const service = createService();

    expect(service.language()).toBe('fr');
    expect(document.documentElement.lang).toBe('fr');
  });

  it('uses en from browser en-US when localStorage is empty', () => {
    setBrowserLanguages(['en-US', 'en'], 'en-US');

    const service = createService();

    expect(service.language()).toBe('en');
    expect(document.documentElement.lang).toBe('en');
  });

  it('falls back to it when the browser language is not supported', () => {
    setBrowserLanguages(['de-DE', 'de'], 'de-DE');

    const service = createService();

    expect(service.language()).toBe('it');
    expect(document.documentElement.lang).toBe('it');
  });

  it('ignores an invalid localStorage language and uses the browser language', () => {
    window.localStorage.setItem(STORAGE_KEY, 'es');
    setBrowserLanguages(['fr-FR', 'fr'], 'fr-FR');

    const service = createService();

    expect(service.language()).toBe('fr');
    expect(document.documentElement.lang).toBe('fr');
  });

  it('stores the user selected language', () => {
    setBrowserLanguages(['fr-FR', 'fr'], 'fr-FR');

    const service = createService();
    service.setLanguage('en');

    expect(service.language()).toBe('en');
    expect(window.localStorage.getItem(STORAGE_KEY)).toBe('en');
    expect(document.documentElement.lang).toBe('en');
  });

  it('interpolates preview counters', () => {
    const service = createService();

    service.setLanguage('it');
    expect(service.t('leaveRequest.preview.holidayDaysCount', { count: 2 })).toBe('Festivita: 2');
    service.setLanguage('en');
    expect(service.t('leaveRequest.preview.weeklyNonWorkingDaysCount', { count: 3 })).toBe('Weekly non-working days: 3');
  });

  it('keeps the holiday preview and overview keys aligned across supported languages', () => {
    const keys = [
      'leaveRequest.preview.holiday',
      'leaveRequest.preview.excludedDays',
      'leaveRequest.preview.weeklyNonWorkingDaysCount',
      'leaveRequest.preview.holidayDaysCount',
      'leaveRequestOverview.legend.holiday',
      'leaveRequest.overview.holidayDay',
      'leaveRequestOverview.actions.exportExcel',
      'leaveRequestOverview.export.total',
      'leaveRequestOverview.export.error'
    ] as const;

    for (const language of ['it', 'fr', 'en'] as const) {
      for (const key of keys) {
        expect(I18N_MESSAGES[language][key]).toBeTruthy();
      }
    }
  });

  it('keeps the document physical delete keys aligned across supported languages', () => {
    const keys = [
      'documentAdministration.actions.deletePhysical',
      'documentAdministration.deletePhysical.confirmTitle',
      'documentAdministration.deletePhysical.confirmMessage',
      'documentAdministration.deletePhysical.confirmAction',
      'documentAdministration.deletePhysical.error.forbidden',
      'documentAdministration.deletePhysical.error.notFound',
      'documentAdministration.deletePhysical.error.conflict',
      'documentAdministration.feedback.deletePhysicalSuccess'
    ] as const;

    for (const language of ['it', 'fr', 'en'] as const) {
      for (const key of keys) {
        expect(I18N_MESSAGES[language][key]).toBeTruthy();
      }
    }
  });

  it('keeps the my profile preference keys aligned across supported languages', () => {
    const keys = [
      'myProfile.sections.personalData',
      'myProfile.sections.security',
      'myProfile.sections.language',
      'myProfile.language.copy',
      'myProfile.language.currentLabel',
      'myProfile.language.selectorLabel',
      'myProfile.language.note',
      'myProfile.language.option.it',
      'myProfile.language.option.fr',
      'myProfile.language.option.en',
      'myProfile.userType.employee',
      'myProfile.userType.tenantUser',
      'myProfile.userType.tenantAdmin',
      'myProfile.userType.platformOperator',
      'myProfile.userType.platformSuperAdmin',
      'myProfile.actions.changePassword'
    ] as const;

    for (const language of ['it', 'fr', 'en'] as const) {
      for (const key of keys) {
        expect(I18N_MESSAGES[language][key]).toBeTruthy();
      }
    }
  });
});

function createService(): I18nService {
  TestBed.configureTestingModule({});
  return TestBed.inject(I18nService);
}

function setBrowserLanguages(languages: readonly string[], language: string): void {
  Object.defineProperty(window.navigator, 'languages', {
    configurable: true,
    value: languages
  });
  Object.defineProperty(window.navigator, 'language', {
    configurable: true,
    value: language
  });
}
