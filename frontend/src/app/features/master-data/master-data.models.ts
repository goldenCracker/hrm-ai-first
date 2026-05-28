import { I18nKey } from '../../core/i18n/i18n.messages';
import {
  DataTableAction,
  DataTableColumn,
  DataTableColumnType,
  DataTableRowActionEvent
} from '../../shared/components/data-table/data-table.models';
import { LookupLoadFn, LookupOption } from '../../shared/lookup/lookup.models';

export type MasterDataCategoryId = 'global' | 'hrBusiness' | 'governanceSecurity';
export type MasterDataColumnKind = DataTableColumnType;
export const DEFAULT_MASTER_DATA_PAGE_SIZE = 20;

export type MasterDataColumn = DataTableColumn<MasterDataRow>;
export type MasterDataRowAction = DataTableAction<MasterDataRow>;
export type MasterDataRowActionEvent = DataTableRowActionEvent<MasterDataRow>;
export type MasterDataFormMode = 'create' | 'edit' | 'view';
export type MasterDataDeleteMode = 'deactivate' | 'physical';
export type MasterDataFormFieldType = 'text' | 'number' | 'email' | 'boolean' | 'lookup' | 'select';
export type MasterDataMutationScope = 'tenant' | 'global';

export interface MasterDataFormSelectOption {
  readonly value: string;
  readonly labelKey: I18nKey;
}

export interface MasterDataFormField {
  readonly key: string;
  readonly labelKey: I18nKey;
  readonly type?: MasterDataFormFieldType;
  readonly required?: boolean;
  readonly readOnly?: boolean;
  readonly modes?: readonly MasterDataFormMode[];
  readonly placeholderKey?: I18nKey;
  readonly searchPlaceholderKey?: I18nKey;
  readonly clearable?: boolean;
  readonly dependsOn?: readonly string[];
  readonly lookupLoadPage?: LookupLoadFn | null;
  readonly lookupLoadPageFactory?: ((getValue: (key: string) => string | null) => LookupLoadFn | null) | null;
  readonly initialOptionResolver?: ((row: MasterDataRow | null) => LookupOption | null) | null;
  readonly defaultValue?: string | number | boolean | null;
  readonly options?: readonly MasterDataFormSelectOption[];
  readonly sectionTitleKey?: I18nKey;
  readonly sectionDescriptionKey?: I18nKey;
  readonly sectionIcon?: string;
}

export interface MasterDataFormConfig {
  readonly modes: readonly MasterDataFormMode[];
  readonly fields: readonly MasterDataFormField[];
}

export interface MasterDataResource {
  readonly id: string;
  readonly titleKey: I18nKey;
  readonly endpoint: string;
  readonly columns: readonly MasterDataColumn[];
  readonly rowActions?: readonly MasterDataRowAction[];
  readonly form?: MasterDataFormConfig;
  readonly autoCode?: boolean;
  readonly mutationScope?: MasterDataMutationScope;
}

export interface MasterDataCategory {
  readonly id: MasterDataCategoryId;
  readonly titleKey: I18nKey;
  readonly resources: readonly MasterDataResource[];
}

export type MasterDataRow = Record<string, unknown>;

export interface MasterDataQuery {
  readonly page: number;
  readonly size: number;
  readonly search?: string;
  readonly filters?: Readonly<Record<string, string>>;
}

export interface MasterDataPage<T> {
  readonly content: readonly T[];
  readonly page: number;
  readonly size: number;
  readonly totalElements: number;
  readonly totalPages: number;
  readonly first: boolean;
  readonly last: boolean;
}

export type MasterDataMutationRequest = Record<string, unknown>;

const LOCALIZED_LABEL_FIELDS: readonly MasterDataFormField[] = [
  {
    key: 'nameIt',
    labelKey: 'masterData.columns.nameIt',
    sectionTitleKey: 'masterData.form.sections.localizedLabels',
    sectionDescriptionKey: 'masterData.form.sections.localizedLabelsDescription',
    sectionIcon: 'ki-filled ki-translate'
  },
  {
    key: 'nameFr',
    labelKey: 'masterData.columns.nameFr',
    sectionTitleKey: 'masterData.form.sections.localizedLabels',
    sectionDescriptionKey: 'masterData.form.sections.localizedLabelsDescription',
    sectionIcon: 'ki-filled ki-translate'
  },
  {
    key: 'nameEn',
    labelKey: 'masterData.columns.nameEn',
    sectionTitleKey: 'masterData.form.sections.localizedLabels',
    sectionDescriptionKey: 'masterData.form.sections.localizedLabelsDescription',
    sectionIcon: 'ki-filled ki-translate'
  }
] as const;

export const EMPTY_MASTER_DATA_PAGE: MasterDataPage<MasterDataRow> = {
  content: [],
  page: 0,
  size: DEFAULT_MASTER_DATA_PAGE_SIZE,
  totalElements: 0,
  totalPages: 0,
  first: true,
  last: true
};

const CODE_COLUMN: MasterDataColumn = {
  key: 'code',
  labelKey: 'masterData.columns.code'
};

const NAME_COLUMN: MasterDataColumn = {
  key: 'name',
  labelKey: 'masterData.columns.name'
};

const ACTIVE_COLUMN: MasterDataColumn = {
  key: 'active',
  labelKey: 'masterData.columns.active',
  type: 'boolean'
};

const UPDATED_AT_COLUMN: MasterDataColumn = {
  key: 'updatedAt',
  labelKey: 'masterData.columns.updatedAt',
  type: 'datetime'
};

const CALCULATION_MODE_COLUMN: MasterDataColumn = {
  key: 'calculationMode',
  labelKey: 'masterData.columns.calculationMode'
};

const UNIT_TYPE_COLUMN: MasterDataColumn = {
  key: 'unitType',
  labelKey: 'masterData.columns.unitType'
};

const AFFECTS_BALANCE_COLUMN: MasterDataColumn = {
  key: 'affectsBalance',
  labelKey: 'masterData.columns.affectsBalance',
  type: 'boolean'
};

const REQUIRES_APPROVAL_COLUMN: MasterDataColumn = {
  key: 'requiresApproval',
  labelKey: 'masterData.columns.requiresApproval',
  type: 'boolean'
};

const DOCUMENT_AREA_COLUMN: MasterDataColumn = {
  key: 'documentArea',
  labelKey: 'masterData.columns.documentArea'
};

const DOCUMENT_TYPE_NAME_COLUMN: MasterDataColumn = {
  key: 'documentTypeName',
  labelKey: 'masterData.columns.documentType'
};

const PAYROLL_KIND_COLUMN: MasterDataColumn = {
  key: 'payrollKind',
  labelKey: 'masterData.columns.payrollKind'
};

const EMPLOYEE_VISIBLE_DEFAULT_COLUMN: MasterDataColumn = {
  key: 'employeeVisibleDefault',
  labelKey: 'masterData.columns.employeeVisibleDefault',
  type: 'boolean'
};

const DOWNLOADABLE_DEFAULT_COLUMN: MasterDataColumn = {
  key: 'downloadableDefault',
  labelKey: 'masterData.columns.downloadableDefault',
  type: 'boolean'
};

const SORT_ORDER_COLUMN: MasterDataColumn = {
  key: 'sortOrder',
  labelKey: 'masterData.columns.sortOrder',
  type: 'number'
};

const TENANT_COLUMN: MasterDataColumn = {
  key: 'tenantId',
  labelKey: 'masterData.columns.tenant'
};

const COUNTRY_COLUMN: MasterDataColumn = {
  key: 'country.name',
  labelKey: 'masterData.columns.country'
};

const REGION_COLUMN: MasterDataColumn = {
  key: 'region.name',
  labelKey: 'masterData.columns.region'
};

const AREA_COLUMN: MasterDataColumn = {
  key: 'area.name',
  labelKey: 'masterData.columns.area'
};

const POSTAL_CODE_COLUMN: MasterDataColumn = {
  key: 'postalCode',
  labelKey: 'masterData.columns.postalCode'
};

const CITY_COLUMN: MasterDataColumn = {
  key: 'city',
  labelKey: 'masterData.columns.city'
};

const PROVINCE_CODE_COLUMN: MasterDataColumn = {
  key: 'provinceCode',
  labelKey: 'masterData.columns.provinceCode'
};

const REGEX_PATTERN_COLUMN: MasterDataColumn = {
  key: 'regexPattern',
  labelKey: 'masterData.columns.regexPattern'
};

const SEVERITY_LEVEL_COLUMN: MasterDataColumn = {
  key: 'severityLevel',
  labelKey: 'masterData.columns.severityLevel'
};

const STRONG_AUTH_REQUIRED_COLUMN: MasterDataColumn = {
  key: 'strongAuthRequired',
  labelKey: 'masterData.columns.strongAuthRequired',
  type: 'boolean'
};

const SYSTEM_ROLE_COLUMN: MasterDataColumn = {
  key: 'systemRole',
  labelKey: 'masterData.columns.systemFlag',
  type: 'boolean'
};

const SYSTEM_PERMISSION_COLUMN: MasterDataColumn = {
  key: 'systemPermission',
  labelKey: 'masterData.columns.systemFlag',
  type: 'boolean'
};

function describeConfirmationTarget(row: MasterDataRow): string | null {
  const name = row['name'];
  if (typeof name === 'string' && name.trim().length > 0) {
    return name;
  }

  const code = row['code'];
  if (typeof code === 'string' && code.trim().length > 0) {
    return code;
  }

  const id = row['id'];
  return typeof id === 'string' && id.trim().length > 0 ? id : null;
}

const STANDARD_CRUD_ROW_ACTIONS: readonly MasterDataRowAction[] = [
  {
    id: 'view',
    labelKey: 'masterData.actions.view'
  },
  {
    id: 'edit',
    labelKey: 'masterData.actions.edit'
  },
  {
    id: 'deactivate',
    labelKey: 'masterData.actions.delete',
    tone: 'danger',
    confirmation: {
      titleKey: 'masterData.delete.confirmTitle',
      messageKey: 'masterData.delete.confirmMessage',
      confirmLabelKey: 'masterData.delete.confirmAction',
      cancelLabelKey: 'masterData.form.cancel',
      severity: 'warning',
      targetLabelKey: 'confirmDialog.target.selectedEntity',
      targetValue: (row) => describeConfirmationTarget(row)
    }
  }
] as const;

const PHYSICAL_DELETE_ROW_ACTION: readonly MasterDataRowAction[] = [
  {
    id: 'deletePhysical',
    labelKey: 'masterData.actions.deletePhysical',
    tone: 'danger',
    confirmation: {
      titleKey: 'masterData.deletePhysical.confirmTitle',
      messageKey: 'masterData.deletePhysical.confirmMessage',
      confirmLabelKey: 'masterData.deletePhysical.confirmAction',
      cancelLabelKey: 'masterData.form.cancel',
      severity: 'danger',
      targetLabelKey: 'confirmDialog.target.selectedEntity',
      targetValue: (row) => describeConfirmationTarget(row)
    }
  } as const
];

const STANDARD_CRUD_WITH_PHYSICAL_DELETE_ROW_ACTIONS: readonly MasterDataRowAction[] = [
  ...STANDARD_CRUD_ROW_ACTIONS,
  ...PHYSICAL_DELETE_ROW_ACTION
];

const DOCUMENT_TYPE_ROW_ACTIONS: readonly MasterDataRowAction[] = [
  {
    id: 'view',
    labelKey: 'masterData.actions.view'
  },
  {
    id: 'edit',
    labelKey: 'masterData.actions.edit'
  },
  {
    id: 'deactivate',
    labelKey: 'masterData.actions.delete',
    tone: 'danger',
    visible: (row) => row['systemDefault'] !== true,
    confirmation: {
      titleKey: 'masterData.delete.confirmTitle',
      messageKey: 'masterData.delete.confirmMessage',
      confirmLabelKey: 'masterData.delete.confirmAction',
      cancelLabelKey: 'masterData.form.cancel',
      severity: 'warning',
      targetLabelKey: 'confirmDialog.target.selectedEntity',
      targetValue: (row) => describeConfirmationTarget(row)
    }
  },
  {
    id: 'deletePhysical',
    labelKey: 'masterData.actions.deletePhysical',
    tone: 'danger',
    visible: (row) => row['systemDefault'] !== true,
    confirmation: {
      titleKey: 'masterData.deletePhysical.confirmTitle',
      messageKey: 'masterData.deletePhysical.confirmMessage',
      confirmLabelKey: 'masterData.deletePhysical.confirmAction',
      cancelLabelKey: 'masterData.form.cancel',
      severity: 'danger',
      targetLabelKey: 'confirmDialog.target.selectedEntity',
      targetValue: (row) => describeConfirmationTarget(row)
    }
  }
] as const;

const STANDARD_CRUD_FORM: MasterDataFormConfig = {
  modes: ['create', 'edit', 'view'],
  fields: [
    {
      key: 'code',
      labelKey: 'masterData.columns.code',
      required: true
    },
    {
      key: 'name',
      labelKey: 'masterData.columns.name',
      required: true
    },
    {
      key: 'active',
      labelKey: 'masterData.columns.active',
      type: 'boolean'
    }
  ]
} as const;

const STANDARD_CRUD_AUTO_CODE_FORM: MasterDataFormConfig = {
  modes: ['create', 'edit', 'view'],
  fields: [
    {
      key: 'code',
      labelKey: 'masterData.columns.code',
      readOnly: true,
      modes: ['edit', 'view']
    },
    {
      key: 'name',
      labelKey: 'masterData.columns.name',
      required: true
    },
    {
      key: 'active',
      labelKey: 'masterData.columns.active',
      type: 'boolean'
    }
  ]
} as const;

function withLocalizedLabelFields(form: MasterDataFormConfig): MasterDataFormConfig {
  return {
    ...form,
    fields: [...form.fields, ...LOCALIZED_LABEL_FIELDS]
  };
}

const LEAVE_REQUEST_TYPE_CRUD_AUTO_CODE_FORM: MasterDataFormConfig = {
  modes: ['create', 'edit', 'view'],
  fields: [
    // Card 1: General identity
    {
      key: 'name',
      labelKey: 'masterData.columns.name',
      required: true,
      sectionTitleKey: 'masterData.form.sections.leaveRequestTypeGeneral',
      sectionDescriptionKey: 'masterData.form.sections.leaveRequestTypeGeneralDescription',
      sectionIcon: 'ki-filled ki-notepad'
    },
    {
      key: 'code',
      labelKey: 'masterData.columns.code',
      readOnly: true,
      modes: ['edit', 'view'],
      sectionTitleKey: 'masterData.form.sections.leaveRequestTypeGeneral',
      sectionDescriptionKey: 'masterData.form.sections.leaveRequestTypeGeneralDescription',
      sectionIcon: 'ki-filled ki-notepad'
    },
    {
      key: 'active',
      labelKey: 'masterData.columns.active',
      type: 'boolean',
      sectionTitleKey: 'masterData.form.sections.leaveRequestTypeGeneral',
      sectionDescriptionKey: 'masterData.form.sections.leaveRequestTypeGeneralDescription',
      sectionIcon: 'ki-filled ki-notepad'
    },
    // Card 2: Duration calculation
    {
      key: 'calculationMode',
      labelKey: 'masterData.columns.calculationMode',
      type: 'select',
      required: true,
      defaultValue: 'BUSINESS_DAYS',
      sectionTitleKey: 'masterData.form.sections.leaveRequestTypeDuration',
      sectionDescriptionKey: 'masterData.form.sections.leaveRequestTypeDurationDescription',
      sectionIcon: 'ki-filled ki-calendar-2',
      options: [
        {
          value: 'BUSINESS_DAYS',
          labelKey: 'masterData.leaveRequestType.calculationMode.businessDays'
        },
        {
          value: 'CALENDAR_DAYS',
          labelKey: 'masterData.leaveRequestType.calculationMode.calendarDays'
        }
      ]
    },
    {
      key: 'unitType',
      labelKey: 'masterData.columns.unitType',
      type: 'select',
      required: true,
      defaultValue: 'DAYS',
      sectionTitleKey: 'masterData.form.sections.leaveRequestTypeDuration',
      sectionDescriptionKey: 'masterData.form.sections.leaveRequestTypeDurationDescription',
      sectionIcon: 'ki-filled ki-calendar-2',
      options: [
        {
          value: 'DAYS',
          labelKey: 'masterData.leaveRequestType.unitType.days'
        },
        {
          value: 'HOURS',
          labelKey: 'masterData.leaveRequestType.unitType.hours'
        },
        {
          value: 'HALF_DAY',
          labelKey: 'masterData.leaveRequestType.unitType.halfDay'
        }
      ]
    },
    {
      key: 'excludeHolidays',
      labelKey: 'masterData.columns.excludeHolidays',
      type: 'boolean',
      defaultValue: true,
      sectionTitleKey: 'masterData.form.sections.leaveRequestTypeDuration',
      sectionDescriptionKey: 'masterData.form.sections.leaveRequestTypeDurationDescription',
      sectionIcon: 'ki-filled ki-calendar-2'
    },
    {
      key: 'excludeWeeklyNonWorkingDays',
      labelKey: 'masterData.columns.excludeWeeklyNonWorkingDays',
      type: 'boolean',
      defaultValue: true,
      sectionTitleKey: 'masterData.form.sections.leaveRequestTypeDuration',
      sectionDescriptionKey: 'masterData.form.sections.leaveRequestTypeDurationDescription',
      sectionIcon: 'ki-filled ki-calendar-2'
    },
    // Card 3: Rules and requirements
    {
      key: 'affectsBalance',
      labelKey: 'masterData.columns.affectsBalance',
      type: 'boolean',
      defaultValue: true,
      sectionTitleKey: 'masterData.form.sections.leaveRequestTypePolicies',
      sectionDescriptionKey: 'masterData.form.sections.leaveRequestTypePoliciesDescription',
      sectionIcon: 'ki-filled ki-check-circle'
    },
    {
      key: 'requiresApproval',
      labelKey: 'masterData.columns.requiresApproval',
      type: 'boolean',
      defaultValue: true,
      sectionTitleKey: 'masterData.form.sections.leaveRequestTypePolicies',
      sectionDescriptionKey: 'masterData.form.sections.leaveRequestTypePoliciesDescription',
      sectionIcon: 'ki-filled ki-check-circle'
    },
    {
      key: 'requiresReason',
      labelKey: 'masterData.columns.requiresReason',
      type: 'boolean',
      defaultValue: false,
      sectionTitleKey: 'masterData.form.sections.leaveRequestTypePolicies',
      sectionDescriptionKey: 'masterData.form.sections.leaveRequestTypePoliciesDescription',
      sectionIcon: 'ki-filled ki-check-circle'
    },
    {
      key: 'requiresAttachment',
      labelKey: 'masterData.columns.requiresAttachment',
      type: 'boolean',
      defaultValue: false,
      sectionTitleKey: 'masterData.form.sections.leaveRequestTypePolicies',
      sectionDescriptionKey: 'masterData.form.sections.leaveRequestTypePoliciesDescription',
      sectionIcon: 'ki-filled ki-check-circle'
    }
  ]
} as const;

const DOCUMENT_TYPE_CRUD_AUTO_CODE_FORM: MasterDataFormConfig = {
  modes: ['create', 'edit', 'view'],
  fields: [
    {
      key: 'name',
      labelKey: 'masterData.columns.name',
      required: true,
      sectionTitleKey: 'masterData.form.sections.documentTypeGeneral',
      sectionDescriptionKey: 'masterData.form.sections.documentTypeGeneralDescription',
      sectionIcon: 'ki-filled ki-notepad'
    },
    {
      key: 'code',
      labelKey: 'masterData.columns.code',
      readOnly: true,
      modes: ['edit', 'view'],
      sectionTitleKey: 'masterData.form.sections.documentTypeGeneral',
      sectionDescriptionKey: 'masterData.form.sections.documentTypeGeneralDescription',
      sectionIcon: 'ki-filled ki-notepad'
    },
    {
      key: 'active',
      labelKey: 'masterData.columns.active',
      type: 'boolean',
      sectionTitleKey: 'masterData.form.sections.documentTypeGeneral',
      sectionDescriptionKey: 'masterData.form.sections.documentTypeGeneralDescription',
      sectionIcon: 'ki-filled ki-notepad'
    },
    {
      key: 'documentArea',
      labelKey: 'masterData.columns.documentArea',
      type: 'select',
      required: true,
      defaultValue: 'OTHER',
      sectionTitleKey: 'masterData.form.sections.documentTypeClassification',
      sectionDescriptionKey: 'masterData.form.sections.documentTypeClassificationDescription',
      sectionIcon: 'ki-filled ki-category',
      options: [
        { value: 'PAYROLL', labelKey: 'masterData.documentArea.payroll' },
        { value: 'CONTRACT', labelKey: 'masterData.documentArea.contract' },
        { value: 'EMPLOYEE_DOCUMENT', labelKey: 'masterData.documentArea.employeeDocument' },
        { value: 'HR_COMMUNICATION', labelKey: 'masterData.documentArea.hrCommunication' },
        { value: 'HR_INTERNAL', labelKey: 'masterData.documentArea.hrInternal' },
        { value: 'OTHER', labelKey: 'masterData.documentArea.other' }
      ]
    },
    {
      key: 'sortOrder',
      labelKey: 'masterData.columns.sortOrder',
      type: 'number',
      sectionTitleKey: 'masterData.form.sections.documentTypeClassification',
      sectionDescriptionKey: 'masterData.form.sections.documentTypeClassificationDescription',
      sectionIcon: 'ki-filled ki-category'
    },
    {
      key: 'employeeVisibleDefault',
      labelKey: 'masterData.columns.employeeVisibleDefault',
      type: 'boolean',
      defaultValue: false,
      sectionTitleKey: 'masterData.form.sections.documentTypeDefaults',
      sectionDescriptionKey: 'masterData.form.sections.documentTypeDefaultsDescription',
      sectionIcon: 'ki-filled ki-setting-2'
    },
    {
      key: 'downloadableDefault',
      labelKey: 'masterData.columns.downloadableDefault',
      type: 'boolean',
      defaultValue: false,
      sectionTitleKey: 'masterData.form.sections.documentTypeDefaults',
      sectionDescriptionKey: 'masterData.form.sections.documentTypeDefaultsDescription',
      sectionIcon: 'ki-filled ki-setting-2'
    },
    {
      key: 'systemDefault',
      labelKey: 'masterData.columns.systemFlag',
      type: 'boolean',
      readOnly: true,
      modes: ['view'],
      sectionTitleKey: 'masterData.form.sections.documentTypeDefaults',
      sectionDescriptionKey: 'masterData.form.sections.documentTypeDefaultsDescription',
      sectionIcon: 'ki-filled ki-setting-2'
    }
  ]
} as const;

const PAYROLL_DOCUMENT_TYPE_CRUD_AUTO_CODE_FORM: MasterDataFormConfig = {
  modes: ['create', 'edit', 'view'],
  fields: [
    {
      key: 'name',
      labelKey: 'masterData.columns.name',
      required: true
    },
    {
      key: 'code',
      labelKey: 'masterData.columns.code',
      readOnly: true,
      modes: ['edit', 'view']
    },
    {
      key: 'active',
      labelKey: 'masterData.columns.active',
      type: 'boolean'
    },
    {
      key: 'description',
      labelKey: 'masterData.columns.description'
    },
    {
      key: 'documentTypeId',
      labelKey: 'masterData.columns.documentType',
      type: 'lookup',
      required: true,
      placeholderKey: 'masterData.form.selectDocumentType',
      searchPlaceholderKey: 'lookupSelect.searchPlaceholder',
      clearable: true
    },
    {
      key: 'payrollKind',
      labelKey: 'masterData.columns.payrollKind',
      type: 'select',
      required: true,
      defaultValue: 'MONTHLY',
      options: [
        { value: 'MONTHLY', labelKey: 'masterData.payrollKind.monthly' },
        { value: 'BONUS', labelKey: 'masterData.payrollKind.bonus' },
        { value: 'FINAL_SETTLEMENT', labelKey: 'masterData.payrollKind.finalSettlement' },
        { value: 'CORRECTION', labelKey: 'masterData.payrollKind.correction' },
        { value: 'OTHER', labelKey: 'masterData.payrollKind.other' }
      ]
    },
    {
      key: 'sortOrder',
      labelKey: 'masterData.columns.sortOrder',
      type: 'number'
    },
    {
      key: 'systemDefault',
      labelKey: 'masterData.columns.systemFlag',
      type: 'boolean',
      readOnly: true,
      modes: ['view']
    }
  ]
} as const;

const REGION_CRUD_AUTO_CODE_FORM: MasterDataFormConfig = {
  modes: ['create', 'edit', 'view'],
  fields: [
    {
      key: 'countryId',
      labelKey: 'masterData.columns.country',
      type: 'lookup',
      required: true,
      placeholderKey: 'masterData.form.selectCountry',
      searchPlaceholderKey: 'lookupSelect.searchPlaceholder',
      clearable: true
    },
    {
      key: 'code',
      labelKey: 'masterData.columns.code',
      readOnly: true,
      modes: ['edit', 'view']
    },
    {
      key: 'name',
      labelKey: 'masterData.columns.name',
      required: true
    },
    {
      key: 'active',
      labelKey: 'masterData.columns.active',
      type: 'boolean'
    }
  ]
} as const;

const AREA_CRUD_AUTO_CODE_FORM: MasterDataFormConfig = {
  modes: ['create', 'edit', 'view'],
  fields: [
    {
      key: 'countryId',
      labelKey: 'masterData.columns.country',
      type: 'lookup',
      required: true,
      placeholderKey: 'masterData.form.selectCountry',
      searchPlaceholderKey: 'lookupSelect.searchPlaceholder',
      clearable: true
    },
    {
      key: 'regionId',
      labelKey: 'masterData.columns.region',
      type: 'lookup',
      required: true,
      placeholderKey: 'masterData.form.selectRegion',
      searchPlaceholderKey: 'lookupSelect.searchPlaceholder',
      clearable: true,
      dependsOn: ['countryId']
    },
    {
      key: 'code',
      labelKey: 'masterData.columns.code',
      readOnly: true,
      modes: ['edit', 'view']
    },
    {
      key: 'name',
      labelKey: 'masterData.columns.name',
      required: true
    },
    {
      key: 'active',
      labelKey: 'masterData.columns.active',
      type: 'boolean'
    }
  ]
} as const;

const NATIONAL_IDENTIFIER_TYPE_CRUD_AUTO_CODE_FORM: MasterDataFormConfig = {
  modes: ['create', 'edit', 'view'],
  fields: [
    {
      key: 'countryId',
      labelKey: 'masterData.columns.country',
      type: 'lookup',
      required: true,
      placeholderKey: 'masterData.form.selectCountry',
      searchPlaceholderKey: 'lookupSelect.searchPlaceholder',
      clearable: true
    },
    {
      key: 'code',
      labelKey: 'masterData.columns.code',
      readOnly: true,
      modes: ['edit', 'view']
    },
    {
      key: 'name',
      labelKey: 'masterData.columns.name',
      required: true
    },
    {
      key: 'regexPattern',
      labelKey: 'masterData.columns.regexPattern'
    },
    {
      key: 'active',
      labelKey: 'masterData.columns.active',
      type: 'boolean'
    }
  ]
} as const;

const STANDARD_CRUD_AUTO_CODE_SEVERITY_FORM: MasterDataFormConfig = {
  modes: ['create', 'edit', 'view'],
  fields: [
    {
      key: 'code',
      labelKey: 'masterData.columns.code',
      readOnly: true,
      modes: ['edit', 'view']
    },
    {
      key: 'name',
      labelKey: 'masterData.columns.name',
      required: true
    },
    {
      key: 'severityLevel',
      labelKey: 'masterData.columns.severityLevel',
      required: true
    },
    {
      key: 'active',
      labelKey: 'masterData.columns.active',
      type: 'boolean'
    }
  ]
} as const;

export const MASTER_DATA_CATEGORIES: readonly MasterDataCategory[] = [
  {
    id: 'global',
    titleKey: 'masterData.category.global',
    resources: [
      {
        id: 'countries',
        titleKey: 'masterData.entities.countries',
        endpoint: '/api/master-data/global/countries',
        columns: [
          { key: 'isoCode', labelKey: 'masterData.columns.code' },
          NAME_COLUMN,
          ACTIVE_COLUMN,
          UPDATED_AT_COLUMN
        ]
      },
      {
        id: 'regions',
        titleKey: 'masterData.entities.regions',
        endpoint: '/api/master-data/global/regions',
        columns: [COUNTRY_COLUMN, CODE_COLUMN, NAME_COLUMN, ACTIVE_COLUMN, UPDATED_AT_COLUMN],
        rowActions: STANDARD_CRUD_WITH_PHYSICAL_DELETE_ROW_ACTIONS,
        form: REGION_CRUD_AUTO_CODE_FORM,
        autoCode: true,
        mutationScope: 'tenant'
      },
      {
        id: 'areas',
        titleKey: 'masterData.entities.areas',
        endpoint: '/api/master-data/global/areas',
        columns: [COUNTRY_COLUMN, REGION_COLUMN, CODE_COLUMN, NAME_COLUMN, ACTIVE_COLUMN, UPDATED_AT_COLUMN],
        rowActions: STANDARD_CRUD_WITH_PHYSICAL_DELETE_ROW_ACTIONS,
        form: AREA_CRUD_AUTO_CODE_FORM,
        autoCode: true,
        mutationScope: 'tenant'
      },
      {
        id: 'zip-codes',
        titleKey: 'masterData.entities.zipCodes',
        endpoint: '/api/master-data/global/zip-codes',
        columns: [
          { key: 'country.code', labelKey: 'masterData.columns.country' },
          POSTAL_CODE_COLUMN,
          CITY_COLUMN,
          PROVINCE_CODE_COLUMN,
          ACTIVE_COLUMN
        ]
      },
      {
        id: 'currencies',
        titleKey: 'masterData.entities.currencies',
        endpoint: '/api/master-data/global/currencies',
        columns: [CODE_COLUMN, NAME_COLUMN, ACTIVE_COLUMN, UPDATED_AT_COLUMN]
      },
      {
        id: 'genders',
        titleKey: 'masterData.entities.genders',
        endpoint: '/api/master-data/global/genders',
        columns: [CODE_COLUMN, NAME_COLUMN, ACTIVE_COLUMN, UPDATED_AT_COLUMN]
      },
      {
        id: 'marital-statuses',
        titleKey: 'masterData.entities.maritalStatuses',
        endpoint: '/api/master-data/global/marital-statuses',
        columns: [CODE_COLUMN, NAME_COLUMN, ACTIVE_COLUMN, UPDATED_AT_COLUMN]
      },
      {
        id: 'national-identifier-types',
        titleKey: 'masterData.entities.nationalIdentifierTypes',
        endpoint: '/api/master-data/global/national-identifier-types',
        columns: [COUNTRY_COLUMN, CODE_COLUMN, NAME_COLUMN, REGEX_PATTERN_COLUMN, ACTIVE_COLUMN, UPDATED_AT_COLUMN],
        rowActions: STANDARD_CRUD_ROW_ACTIONS,
        form: NATIONAL_IDENTIFIER_TYPE_CRUD_AUTO_CODE_FORM,
        autoCode: true,
        mutationScope: 'global'
      }
    ]
  },
  {
    id: 'hrBusiness',
    titleKey: 'masterData.category.hrBusiness',
    resources: [
      {
        id: 'departments',
        titleKey: 'masterData.entities.departments',
        endpoint: '/api/master-data/hr-business/departments',
        columns: [TENANT_COLUMN, CODE_COLUMN, NAME_COLUMN, ACTIVE_COLUMN, UPDATED_AT_COLUMN],
        rowActions: STANDARD_CRUD_WITH_PHYSICAL_DELETE_ROW_ACTIONS,
        form: withLocalizedLabelFields(STANDARD_CRUD_AUTO_CODE_FORM),
        autoCode: true,
        mutationScope: 'tenant'
      },
      {
        id: 'job-titles',
        titleKey: 'masterData.entities.jobTitles',
        endpoint: '/api/master-data/hr-business/job-titles',
        columns: [TENANT_COLUMN, CODE_COLUMN, NAME_COLUMN, ACTIVE_COLUMN, UPDATED_AT_COLUMN],
        rowActions: STANDARD_CRUD_WITH_PHYSICAL_DELETE_ROW_ACTIONS,
        form: withLocalizedLabelFields(STANDARD_CRUD_AUTO_CODE_FORM),
        autoCode: true,
        mutationScope: 'tenant'
      },
      {
        id: 'contract-types',
        titleKey: 'masterData.entities.contractTypes',
        endpoint: '/api/master-data/hr-business/contract-types',
        columns: [TENANT_COLUMN, CODE_COLUMN, NAME_COLUMN, ACTIVE_COLUMN, UPDATED_AT_COLUMN],
        rowActions: STANDARD_CRUD_WITH_PHYSICAL_DELETE_ROW_ACTIONS,
        form: withLocalizedLabelFields(STANDARD_CRUD_AUTO_CODE_FORM),
        autoCode: true,
        mutationScope: 'tenant'
      },
      {
        id: 'employment-statuses',
        titleKey: 'masterData.entities.employmentStatuses',
        endpoint: '/api/master-data/hr-business/employment-statuses',
        columns: [TENANT_COLUMN, CODE_COLUMN, NAME_COLUMN, ACTIVE_COLUMN, UPDATED_AT_COLUMN],
        rowActions: STANDARD_CRUD_WITH_PHYSICAL_DELETE_ROW_ACTIONS,
        form: withLocalizedLabelFields(STANDARD_CRUD_AUTO_CODE_FORM),
        autoCode: true,
        mutationScope: 'tenant'
      },
      {
        id: 'work-modes',
        titleKey: 'masterData.entities.workModes',
        endpoint: '/api/master-data/hr-business/work-modes',
        columns: [TENANT_COLUMN, CODE_COLUMN, NAME_COLUMN, ACTIVE_COLUMN, UPDATED_AT_COLUMN],
        rowActions: STANDARD_CRUD_WITH_PHYSICAL_DELETE_ROW_ACTIONS,
        form: withLocalizedLabelFields(STANDARD_CRUD_AUTO_CODE_FORM),
        autoCode: true,
        mutationScope: 'tenant'
      },
      {
        id: 'leave-request-types',
        titleKey: 'masterData.entities.leaveRequestTypes',
        endpoint: '/api/master-data/hr-business/leave-request-types',
        columns: [
          TENANT_COLUMN,
          CODE_COLUMN,
          NAME_COLUMN,
          CALCULATION_MODE_COLUMN,
          UNIT_TYPE_COLUMN,
          AFFECTS_BALANCE_COLUMN,
          REQUIRES_APPROVAL_COLUMN,
          ACTIVE_COLUMN,
          UPDATED_AT_COLUMN
        ],
        rowActions: STANDARD_CRUD_WITH_PHYSICAL_DELETE_ROW_ACTIONS,
        form: withLocalizedLabelFields(LEAVE_REQUEST_TYPE_CRUD_AUTO_CODE_FORM),
        autoCode: true,
        mutationScope: 'tenant'
      },
      {
        id: 'document-types',
        titleKey: 'masterData.entities.documentTypes',
        endpoint: '/api/master-data/hr-business/document-types',
        columns: [
          TENANT_COLUMN,
          CODE_COLUMN,
          NAME_COLUMN,
          DOCUMENT_AREA_COLUMN,
          EMPLOYEE_VISIBLE_DEFAULT_COLUMN,
          DOWNLOADABLE_DEFAULT_COLUMN,
          { key: 'systemDefault', labelKey: 'masterData.columns.systemFlag', type: 'boolean' },
          SORT_ORDER_COLUMN,
          ACTIVE_COLUMN,
          UPDATED_AT_COLUMN
        ],
        rowActions: DOCUMENT_TYPE_ROW_ACTIONS,
        form: withLocalizedLabelFields(DOCUMENT_TYPE_CRUD_AUTO_CODE_FORM),
        autoCode: true,
        mutationScope: 'tenant'
      },
      {
        id: 'payroll-document-types',
        titleKey: 'masterData.entities.payrollDocumentTypes',
        endpoint: '/api/master-data/hr-business/payroll-document-types',
        columns: [
          TENANT_COLUMN,
          CODE_COLUMN,
          NAME_COLUMN,
          DOCUMENT_TYPE_NAME_COLUMN,
          PAYROLL_KIND_COLUMN,
          SORT_ORDER_COLUMN,
          ACTIVE_COLUMN,
          { key: 'systemDefault', labelKey: 'masterData.columns.systemFlag', type: 'boolean' },
          UPDATED_AT_COLUMN
        ],
        rowActions: DOCUMENT_TYPE_ROW_ACTIONS,
        form: withLocalizedLabelFields(PAYROLL_DOCUMENT_TYPE_CRUD_AUTO_CODE_FORM),
        autoCode: true,
        mutationScope: 'tenant'
      },
      {
        id: 'device-types',
        titleKey: 'masterData.entities.deviceTypes',
        endpoint: '/api/master-data/hr-business/device-types',
        columns: [TENANT_COLUMN, CODE_COLUMN, NAME_COLUMN, ACTIVE_COLUMN, UPDATED_AT_COLUMN],
        rowActions: STANDARD_CRUD_WITH_PHYSICAL_DELETE_ROW_ACTIONS,
        form: withLocalizedLabelFields(STANDARD_CRUD_AUTO_CODE_FORM),
        autoCode: true,
        mutationScope: 'tenant'
      },
      {
        id: 'device-brands',
        titleKey: 'masterData.entities.deviceBrands',
        endpoint: '/api/master-data/hr-business/device-brands',
        columns: [TENANT_COLUMN, CODE_COLUMN, NAME_COLUMN, ACTIVE_COLUMN, UPDATED_AT_COLUMN],
        rowActions: STANDARD_CRUD_WITH_PHYSICAL_DELETE_ROW_ACTIONS,
        form: STANDARD_CRUD_AUTO_CODE_FORM,
        autoCode: true,
        mutationScope: 'tenant'
      },
      {
        id: 'device-statuses',
        titleKey: 'masterData.entities.deviceStatuses',
        endpoint: '/api/master-data/hr-business/device-statuses',
        columns: [TENANT_COLUMN, CODE_COLUMN, NAME_COLUMN, ACTIVE_COLUMN, UPDATED_AT_COLUMN],
        rowActions: STANDARD_CRUD_WITH_PHYSICAL_DELETE_ROW_ACTIONS,
        form: withLocalizedLabelFields(STANDARD_CRUD_AUTO_CODE_FORM),
        autoCode: true,
        mutationScope: 'tenant'
      }
    ]
  },
  {
    id: 'governanceSecurity',
    titleKey: 'masterData.category.governanceSecurity',
    resources: [
      {
        id: 'user-types',
        titleKey: 'masterData.entities.userTypes',
        endpoint: '/api/master-data/governance-security/user-types',
        columns: [CODE_COLUMN, NAME_COLUMN, ACTIVE_COLUMN, UPDATED_AT_COLUMN]
      },
      {
        id: 'authentication-methods',
        titleKey: 'masterData.entities.authenticationMethods',
        endpoint: '/api/master-data/governance-security/authentication-methods',
        columns: [CODE_COLUMN, NAME_COLUMN, STRONG_AUTH_REQUIRED_COLUMN, ACTIVE_COLUMN, UPDATED_AT_COLUMN]
      },
      {
        id: 'disciplinary-action-types',
        titleKey: 'masterData.entities.disciplinaryActionTypes',
        endpoint: '/api/master-data/governance-security/disciplinary-action-types',
        columns: [CODE_COLUMN, NAME_COLUMN, SEVERITY_LEVEL_COLUMN, ACTIVE_COLUMN, UPDATED_AT_COLUMN],
        rowActions: STANDARD_CRUD_WITH_PHYSICAL_DELETE_ROW_ACTIONS,
        form: STANDARD_CRUD_AUTO_CODE_SEVERITY_FORM,
        autoCode: true,
        mutationScope: 'global'
      },
      {
        id: 'smtp-encryption-types',
        titleKey: 'masterData.entities.smtpEncryptionTypes',
        endpoint: '/api/master-data/governance-security/smtp-encryption-types',
        columns: [CODE_COLUMN, NAME_COLUMN, ACTIVE_COLUMN, UPDATED_AT_COLUMN]
      },
      {
        id: 'company-profile-types',
        titleKey: 'masterData.entities.companyProfileTypes',
        endpoint: '/api/master-data/governance-security/company-profile-types',
        columns: [TENANT_COLUMN, CODE_COLUMN, NAME_COLUMN, ACTIVE_COLUMN, UPDATED_AT_COLUMN],
        rowActions: STANDARD_CRUD_WITH_PHYSICAL_DELETE_ROW_ACTIONS,
        form: withLocalizedLabelFields(STANDARD_CRUD_AUTO_CODE_FORM),
        autoCode: true,
        mutationScope: 'tenant'
      },
      {
        id: 'office-location-types',
        titleKey: 'masterData.entities.officeLocationTypes',
        endpoint: '/api/master-data/governance-security/office-location-types',
        columns: [TENANT_COLUMN, CODE_COLUMN, NAME_COLUMN, ACTIVE_COLUMN, UPDATED_AT_COLUMN],
        rowActions: STANDARD_CRUD_WITH_PHYSICAL_DELETE_ROW_ACTIONS,
        form: STANDARD_CRUD_AUTO_CODE_FORM,
        autoCode: true,
        mutationScope: 'tenant'
      }
    ]
  }
] as const;
