export interface MyDocumentsReference {
  readonly id: string;
  readonly code: string;
  readonly name: string;
  readonly nameIt?: string | null;
  readonly nameFr?: string | null;
  readonly nameEn?: string | null;
}

export type MyDocumentStatus = 'DRAFT' | 'PUBLISHED';

export interface MyDocument {
  readonly id: string;
  readonly tenant: MyDocumentsReference | null;
  readonly companyProfile: MyDocumentsReference | null;
  readonly employee: MyDocumentsReference | null;
  readonly contract: MyDocumentsReference | null;
  readonly documentType: MyDocumentsReference | null;
  readonly payrollDocumentType: MyDocumentsReference | null;
  readonly uploadedBy: MyDocumentsReference | null;
  readonly title: string | null;
  readonly originalFilename: string | null;
  readonly contentType: string | null;
  readonly fileSizeBytes: number | null;
  readonly periodYear: number | null;
  readonly periodMonth: number | null;
  readonly status: MyDocumentStatus;
  readonly downloadable: boolean;
  readonly publishedAt: string | null;
  readonly issuerName: string | null;
  readonly uploadedAt: string | null;
}
