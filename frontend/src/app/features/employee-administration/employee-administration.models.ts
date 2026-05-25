import {
  DataTableAction,
  DataTableColumn,
  DataTablePage,
  DataTableRow,
  DataTableRowActionEvent
} from '../../shared/components/data-table/data-table.models';

export const DEFAULT_EMPLOYEE_ADMIN_PAGE_SIZE = 20;

export interface EmployeeAdministrationReference {
  readonly id: string;
  readonly code: string;
  readonly name: string;
  readonly nameIt?: string | null;
  readonly nameFr?: string | null;
  readonly nameEn?: string | null;
}

export interface EmployeeAdministrationOfficeOption extends EmployeeAdministrationReference {
  readonly companyProfileId: string;
}

export interface EmployeeAdministrationNationalIdentifierTypeOption extends EmployeeAdministrationReference {
  readonly countryCode: string;
  readonly countryName: string;
}

export interface EmployeeAdministrationListItem extends DataTableRow {
  readonly id: string;
  readonly tenant: EmployeeAdministrationReference | null;
  readonly companyProfile: EmployeeAdministrationReference | null;
  readonly office: EmployeeAdministrationReference | null;
  readonly employeeCode: string;
  readonly firstName: string;
  readonly lastName: string;
  readonly email: string | null;
  readonly department: string | null;
  readonly jobTitle: string | null;
  readonly employmentStatus: string | null;
  readonly hireDate: string | null;
  readonly terminationDate: string | null;
  readonly active: boolean | null;
}

export interface EmployeeAdministrationDetail {
  readonly id: string;
  readonly tenant: EmployeeAdministrationReference | null;
  readonly companyProfile: EmployeeAdministrationReference | null;
  readonly office: EmployeeAdministrationReference | null;
  readonly employeeCode: string;
  readonly firstName: string;
  readonly lastName: string;
  readonly fiscalCode: string | null;
  readonly email: string | null;
  readonly residenceCountry: string | null;
  readonly residenceRegion: string | null;
  readonly residenceArea: string | null;
  readonly residenceGlobalZipCode: string | null;
  readonly residenceCity: string | null;
  readonly residenceAddressLine1: string | null;
  readonly residenceStreetNumber: string | null;
  readonly residenceAddressLine2: string | null;
  readonly residencePostalCode: string | null;
  readonly nationalIdentifier: string | null;
  readonly nationalIdentifierType: string | null;
  readonly birthDate: string | null;
  readonly birthCountry: string | null;
  readonly birthRegion: string | null;
  readonly birthArea: string | null;
  readonly birthCity: string | null;
  readonly gender: string | null;
  readonly maritalStatus: string | null;
  readonly internationalPhonePrefix: string | null;
  readonly phoneNumber: string | null;
  readonly emergencyContactName: string | null;
  readonly emergencyContactPhonePrefix: string | null;
  readonly emergencyContactPhoneNumber: string | null;
  readonly hasChildren: boolean | null;
  readonly childrenCount: number | null;
  readonly department: string | null;
  readonly jobTitle: string | null;
  readonly contractType: string | null;
  readonly employmentStatus: string | null;
  readonly workMode: string | null;
  readonly hireDate: string | null;
  readonly terminationDate: string | null;
  readonly active: boolean | null;
  readonly gdprConsentAt: string | null;
  readonly privacyPolicyAcceptedAt: string | null;
  readonly createdAt: string | null;
  readonly updatedAt: string | null;
}

export interface EmployeeAdministrationCreateRequest {
  readonly companyProfileId: string;
  readonly officeId: string | null;
  readonly firstName: string;
  readonly lastName: string;
  readonly fiscalCode: string | null;
  readonly email: string | null;
  readonly residenceCountry: string | null;
  readonly residenceRegion: string | null;
  readonly residenceArea: string | null;
  readonly residenceGlobalZipCode: string | null;
  readonly residenceCity: string | null;
  readonly residenceAddressLine1: string | null;
  readonly residenceStreetNumber: string | null;
  readonly residenceAddressLine2: string | null;
  readonly residencePostalCode: string | null;
  readonly nationalIdentifier: string | null;
  readonly nationalIdentifierType: string | null;
  readonly birthDate: string | null;
  readonly birthCountry: string | null;
  readonly birthRegion: string | null;
  readonly birthArea: string | null;
  readonly birthCity: string | null;
  readonly gender: string | null;
  readonly maritalStatus: string | null;
  readonly internationalPhonePrefix: string | null;
  readonly phoneNumber: string | null;
  readonly emergencyContactName: string | null;
  readonly emergencyContactPhonePrefix: string | null;
  readonly emergencyContactPhoneNumber: string | null;
  readonly hasChildren: boolean;
  readonly childrenCount: number;
  readonly department: string | null;
  readonly jobTitle: string | null;
  readonly contractType: string | null;
  readonly employmentStatus: string;
  readonly workMode: string | null;
  readonly hireDate: string | null;
  readonly terminationDate: string | null;
  readonly active: boolean;
  readonly gdprConsentAt: string | null;
  readonly privacyPolicyAcceptedAt: string | null;
}

export interface EmployeeAdministrationUpdateRequest extends EmployeeAdministrationCreateRequest {
}

export interface EmployeeAdministrationFormOptions {
  readonly tenantId: string;
  readonly companyProfiles: readonly EmployeeAdministrationReference[];
  readonly offices: readonly EmployeeAdministrationOfficeOption[];
  readonly countries: readonly EmployeeAdministrationReference[];
  readonly departments: readonly EmployeeAdministrationReference[];
  readonly jobTitles: readonly EmployeeAdministrationReference[];
  readonly contractTypes: readonly EmployeeAdministrationReference[];
  readonly employmentStatuses: readonly EmployeeAdministrationReference[];
  readonly workModes: readonly EmployeeAdministrationReference[];
  readonly genders: readonly EmployeeAdministrationReference[];
  readonly maritalStatuses: readonly EmployeeAdministrationReference[];
  readonly nationalIdentifierTypes: readonly EmployeeAdministrationNationalIdentifierTypeOption[];
}

export interface EmployeeAdministrationPage<T> extends DataTablePage {
  readonly content: readonly T[];
}

export type EmployeeAdministrationColumn = DataTableColumn;
export type EmployeeAdministrationRowAction = DataTableAction;
export type EmployeeAdministrationRowActionEvent = DataTableRowActionEvent;

export const EMPTY_EMPLOYEE_ADMIN_PAGE: EmployeeAdministrationPage<EmployeeAdministrationListItem> = {
  content: [],
  page: 0,
  size: DEFAULT_EMPLOYEE_ADMIN_PAGE_SIZE,
  totalElements: 0,
  totalPages: 0,
  first: true,
  last: true
};
