import { Component, computed, inject, signal } from '@angular/core';
import { finalize } from 'rxjs';

import { resolveApiErrorMessage } from '../../core/i18n/api-error-message.util';
import { I18nKey } from '../../core/i18n/i18n.messages';
import { I18nService } from '../../core/i18n/i18n.service';
import { resolveLocalizedLabel } from '../../core/i18n/localized-label.util';
import { AppButtonComponent } from '../../shared/components/button/app-button.component';
import { FilterPanelComponent } from '../../shared/components/filter-panel/filter-panel.component';
import { SelfServiceEmployeeLinkNoticeComponent } from '../../shared/components/self-service-employee-link-notice/self-service-employee-link-notice.component';
import { NotificationService } from '../../shared/feedback/notification.service';
import { MyDocument } from './my-documents.models';
import { MyDocumentsService } from './my-documents.service';

type StatusTone = 'draft' | 'published';

interface DocumentTypeFilterOption {
  readonly value: string;
  readonly label: string;
}

@Component({
  selector: 'app-my-documents',
  imports: [AppButtonComponent, FilterPanelComponent, SelfServiceEmployeeLinkNoticeComponent],
  templateUrl: './my-documents.component.html',
  styleUrl: './my-documents.component.scss'
})
export class MyDocumentsComponent {
  private readonly myDocumentsService = inject(MyDocumentsService);
  private readonly notificationService = inject(NotificationService);
  protected readonly i18n = inject(I18nService);

  protected readonly loading = signal(true);
  protected readonly loadError = signal(false);
  protected readonly missingEmployeeLink = signal(false);
  protected readonly openingDocumentId = signal<string | null>(null);
  protected readonly documents = signal<readonly MyDocument[]>([]);
  protected readonly textFilter = signal('');
  protected readonly selectedYear = signal('');
  protected readonly selectedMonth = signal('');
  protected readonly selectedType = signal('');

  protected readonly yearOptions = computed(() =>
    Array.from(
      new Set(
        this.documents()
          .map((document) => document.periodYear)
          .filter((year): year is number => year != null)
      )
    ).sort((left, right) => right - left)
  );

  protected readonly monthOptions = computed(() =>
    Array.from(
      new Set(
        this.documents()
          .map((document) => document.periodMonth)
          .filter((month): month is number => month != null)
      )
    ).sort((left, right) => left - right)
  );

  protected readonly typeOptions = computed(() => {
    const optionByValue = new Map<string, DocumentTypeFilterOption>();
    for (const document of this.documents()) {
      const documentTypeId = document.documentType?.id ?? '';
      if (!documentTypeId || optionByValue.has(documentTypeId)) {
        continue;
      }

      optionByValue.set(documentTypeId, {
        value: documentTypeId,
        label: this.documentTypeLabel(document)
      });
    }

    return Array.from(optionByValue.values())
      .sort((left, right) => left.label.localeCompare(right.label));
  });

  protected readonly filteredDocuments = computed(() => {
    const textFilter = this.textFilter().trim().toLocaleLowerCase();
    const selectedYear = this.selectedYear();
    const selectedMonth = this.selectedMonth();
    const selectedType = this.selectedType();

    return this.documents().filter((document) => {
      const matchesText = !textFilter || this.matchesTextFilter(document, textFilter);
      const matchesYear = !selectedYear || String(document.periodYear ?? '') === selectedYear;
      const matchesMonth = !selectedMonth || String(document.periodMonth ?? '') === selectedMonth;
      const matchesType = !selectedType || document.documentType?.id === selectedType;
      return matchesText && matchesYear && matchesMonth && matchesType;
    });
  });
  protected readonly activeFilterCount = computed(() => {
    let count = 0;

    if (this.textFilter().trim().length > 0) {
      count += 1;
    }

    if (this.selectedYear().trim().length > 0) {
      count += 1;
    }

    if (this.selectedMonth().trim().length > 0) {
      count += 1;
    }

    if (this.selectedType().trim().length > 0) {
      count += 1;
    }

    return count;
  });
  protected readonly hasActiveFilters = computed(() => this.activeFilterCount() > 0);

  constructor() {
    this.load();
  }

  protected retry(): void {
    this.load();
  }

  protected updateTextFilter(value: string): void {
    this.textFilter.set(value);
  }

  protected updateTextFilterFromEvent(event: Event): void {
    this.updateTextFilter((event.target as HTMLInputElement).value);
  }

  protected updateYear(event: Event): void {
    const target = event.target as HTMLSelectElement;
    this.selectedYear.set(target.value);
  }

  protected updateMonth(event: Event): void {
    const target = event.target as HTMLSelectElement;
    this.selectedMonth.set(target.value);
  }

  protected updateType(event: Event): void {
    const target = event.target as HTMLSelectElement;
    this.selectedType.set(target.value);
  }

  protected resetFilters(): void {
    this.textFilter.set('');
    this.selectedYear.set('');
    this.selectedMonth.set('');
    this.selectedType.set('');
  }

  protected monthLabel(month: number | null): string {
    if (month == null) {
      return this.i18n.t('myDocuments.values.notAvailable');
    }
    return String(month).padStart(2, '0');
  }

  protected periodLabel(document: MyDocument): string {
    const year = document.periodYear;
    const month = document.periodMonth;
    if (year == null || month == null) {
      return this.i18n.t('myDocuments.values.notAvailable');
    }

    return `${this.monthLabel(month)}/${year}`;
  }

  protected statusLabel(document: MyDocument): string {
    return document.status === 'PUBLISHED'
      ? this.i18n.t('myDocuments.status.published')
      : this.i18n.t('myDocuments.status.draft');
  }

  protected statusTone(document: MyDocument): StatusTone {
    return document.status === 'PUBLISHED' ? 'published' : 'draft';
  }

  protected documentTypeLabel(document: MyDocument): string {
    return resolveLocalizedLabel(document.documentType, this.i18n.language()) || this.i18n.t('myDocuments.values.notAvailable');
  }

  protected originalFilename(document: MyDocument): string {
    return document.originalFilename?.trim() || this.i18n.t('myDocuments.values.notAvailable');
  }

  protected isDownloadDisabled(document: MyDocument): boolean {
    return !document.downloadable || this.openingDocumentId() === document.id;
  }

  protected openDocument(myDocument: MyDocument): void {
    if (!myDocument.downloadable) {
      return;
    }

    this.openingDocumentId.set(myDocument.id);
    this.myDocumentsService.downloadMyDocument(myDocument.id)
      .pipe(finalize(() => this.openingDocumentId.set(null)))
      .subscribe({
        next: (blob) => {
          const url = URL.createObjectURL(blob);
          const openedWindow = window.open(url, '_blank', 'noopener');
          if (!openedWindow) {
            const anchor = document.createElement('a');
            anchor.href = url;
            anchor.download = this.originalFilename(myDocument);
            anchor.click();
          }
          URL.revokeObjectURL(url);
        },
        error: (error) => {
          this.notificationService.error(this.resolveApiMessage(error, 'myDocuments.errors.download'), {
            titleKey: 'alert.title.danger',
            dismissible: true
          });
        }
      });
  }

  protected publishedLabel(document: MyDocument): string {
    return this.formatDateTime(document.publishedAt);
  }

  protected uploadedLabel(document: MyDocument): string {
    return this.formatDateTime(document.uploadedAt);
  }

  protected trackDocument(_index: number, document: MyDocument): string {
    return document.id;
  }

  private matchesTextFilter(document: MyDocument, textFilter: string): boolean {
    return [
      document.originalFilename,
      document.title,
      document.documentType?.code,
      document.documentType?.name,
      document.employee?.code,
      document.employee?.name,
      document.issuerName,
      document.status,
      this.statusLabel(document)
    ]
      .filter((value): value is string => Boolean(value?.trim()))
      .some((value) => value.toLocaleLowerCase().includes(textFilter));
  }

  private load(): void {
    this.loading.set(true);
    this.loadError.set(false);
    this.missingEmployeeLink.set(false);

    this.myDocumentsService.findMyDocuments()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (documents) => {
          this.documents.set(documents);
          this.ensureSelectedFiltersAreValid();
        },
        error: (error) => {
          this.documents.set([]);
          this.textFilter.set('');
          this.selectedYear.set('');
          this.selectedMonth.set('');
          this.selectedType.set('');
          this.missingEmployeeLink.set(this.isMissingEmployeeLinkError(error));
          this.loadError.set(true);
        }
      });
  }

  private ensureSelectedFiltersAreValid(): void {
    const availableYears = new Set(this.yearOptions().map((year) => String(year)));
    if (this.selectedYear() && !availableYears.has(this.selectedYear())) {
      this.selectedYear.set('');
    }

    const availableMonths = new Set(this.monthOptions().map((month) => String(month)));
    if (this.selectedMonth() && !availableMonths.has(this.selectedMonth())) {
      this.selectedMonth.set('');
    }

    const availableTypes = new Set(this.typeOptions().map((option) => option.value));
    if (this.selectedType() && !availableTypes.has(this.selectedType())) {
      this.selectedType.set('');
    }
  }

  private formatDateTime(value: string | null): string {
    if (!value) {
      return this.i18n.t('myDocuments.values.notAvailable');
    }

    const parsedDate = new Date(value);
    if (Number.isNaN(parsedDate.getTime())) {
      return this.i18n.t('myDocuments.values.notAvailable');
    }

    return new Intl.DateTimeFormat(this.i18n.language(), {
      dateStyle: 'short',
      timeStyle: 'short'
    }).format(parsedDate);
  }

  private isMissingEmployeeLinkError(error: unknown): boolean {
    const code = String((error as { error?: { code?: unknown }; code?: unknown })?.error?.code
      ?? (error as { code?: unknown })?.code
      ?? '').trim();
    return code === 'SELF_SERVICE_EMPLOYEE_LINK_REQUIRED';
  }

  private resolveApiMessage(error: unknown, fallbackKey: I18nKey): string {
    return resolveApiErrorMessage(this.i18n, error, {
      fallbackKey,
      codeKeys: {
        SELF_SERVICE_EMPLOYEE_LINK_REQUIRED: 'myDocuments.errors.missingEmployeeLink'
      }
    });
  }
}
