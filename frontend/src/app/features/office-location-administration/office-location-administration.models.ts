import {
  DataTableAction,
  DataTableColumn,
  DataTablePage,
  DataTableRow,
  DataTableRowActionEvent
} from '../../shared/components/data-table/data-table.models';

export const DEFAULT_OFFICE_LOCATION_ADMIN_PAGE_SIZE = 20;

export interface OfficeLocationAdministrationReference {
  readonly id: string;
  readonly code: string;
  readonly name: string;
}

export interface OfficeLocationAdministrationCompanyProfileOption extends OfficeLocationAdministrationReference {
  readonly tenantId: string;
}

export interface OfficeLocationAdministrationOfficeLocationTypeOption extends OfficeLocationAdministrationReference {
  readonly tenantId: string;
}

export interface OfficeLocationAdministrationRegionOption extends OfficeLocationAdministrationReference {
  readonly tenantId: string;
  readonly countryId: string;
}

export interface OfficeLocationAdministrationAreaOption extends OfficeLocationAdministrationReference {
  readonly tenantId: string;
  readonly countryId: string;
  readonly regionId: string;
}

export interface OfficeLocationAdministrationGlobalZipCodeOption extends OfficeLocationAdministrationReference {
  readonly tenantId: string | null;
  readonly countryId: string;
  readonly regionId: string | null;
  readonly areaId: string | null;
  readonly provinceName?: string | null;
  readonly provinceCode?: string | null;
}

export interface OfficeLocationAdministrationListItem extends DataTableRow {
  readonly id: string;
  readonly tenant: OfficeLocationAdministrationReference;
  readonly companyProfile: OfficeLocationAdministrationReference;
  readonly officeLocationType: OfficeLocationAdministrationReference;
  readonly code: string;
  readonly name: string;
  readonly email: string | null;
  readonly phone: string | null;
  readonly country: OfficeLocationAdministrationReference;
  readonly active: boolean;
  readonly updatedAt: string;
}

export interface OfficeLocationAdministrationDetail extends OfficeLocationAdministrationListItem {
  readonly phoneDialCode: string | null;
  readonly phoneNationalNumber: string | null;
  readonly region: OfficeLocationAdministrationReference | null;
  readonly area: OfficeLocationAdministrationReference | null;
  readonly globalZipCode: OfficeLocationAdministrationReference | null;
  readonly street: string;
  readonly streetNumber: string;
  readonly createdAt: string;
}

export interface OfficeLocationAdministrationQuery {
  readonly page: number;
  readonly size: number;
  readonly search?: string;
  readonly companyProfileId?: string;
  readonly officeLocationTypeId?: string;
  readonly active?: boolean;
}

export interface OfficeLocationAdministrationCreateRequest {
  readonly tenantId: string | null;
  readonly companyProfileId: string;
  readonly officeLocationTypeId: string;
  readonly name: string;
  readonly email: string | null;
  readonly phoneDialCode: string | null;
  readonly phoneNationalNumber: string | null;
  readonly countryId: string;
  readonly regionId: string | null;
  readonly areaId: string | null;
  readonly globalZipCodeId: string | null;
  readonly street: string;
  readonly streetNumber: string;
}

export interface OfficeLocationAdministrationUpdateRequest {
  readonly companyProfileId: string;
  readonly officeLocationTypeId: string;
  readonly name: string;
  readonly email: string | null;
  readonly phoneDialCode: string | null;
  readonly phoneNationalNumber: string | null;
  readonly countryId: string;
  readonly regionId: string | null;
  readonly areaId: string | null;
  readonly globalZipCodeId: string | null;
  readonly street: string;
  readonly streetNumber: string;
}

export interface OfficeLocationAdministrationFormOptions {
  readonly tenants: readonly OfficeLocationAdministrationReference[];
  readonly companyProfiles: readonly OfficeLocationAdministrationCompanyProfileOption[];
  readonly officeLocationTypes: readonly OfficeLocationAdministrationOfficeLocationTypeOption[];
  readonly countries: readonly OfficeLocationAdministrationReference[];
  readonly regions: readonly OfficeLocationAdministrationRegionOption[];
  readonly areas: readonly OfficeLocationAdministrationAreaOption[];
  readonly globalZipCodes: readonly OfficeLocationAdministrationGlobalZipCodeOption[];
}

export interface OfficeLocationAdministrationPage<T> extends DataTablePage {
  readonly content: readonly T[];
}

export type OfficeLocationAdministrationColumn = DataTableColumn;
export type OfficeLocationAdministrationRowAction = DataTableAction;
export type OfficeLocationAdministrationRowActionEvent = DataTableRowActionEvent;

export const EMPTY_OFFICE_LOCATION_ADMIN_PAGE: OfficeLocationAdministrationPage<OfficeLocationAdministrationListItem> = {
  content: [],
  page: 0,
  size: DEFAULT_OFFICE_LOCATION_ADMIN_PAGE_SIZE,
  totalElements: 0,
  totalPages: 0,
  first: true,
  last: true
};
