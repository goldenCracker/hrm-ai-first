ALTER TABLE leave_request_types ADD COLUMN calculation_mode VARCHAR(50);
ALTER TABLE leave_request_types ADD COLUMN exclude_holidays BOOLEAN;
ALTER TABLE leave_request_types ADD COLUMN exclude_weekly_non_working_days BOOLEAN;
ALTER TABLE leave_request_types ADD COLUMN affects_balance BOOLEAN;
ALTER TABLE leave_request_types ADD COLUMN unit_type VARCHAR(50);
ALTER TABLE leave_request_types ADD COLUMN requires_reason BOOLEAN;
ALTER TABLE leave_request_types ADD COLUMN requires_attachment BOOLEAN;

UPDATE leave_request_types
SET calculation_mode = COALESCE(calculation_mode, 'BUSINESS_DAYS'),
    exclude_holidays = COALESCE(exclude_holidays, TRUE),
    exclude_weekly_non_working_days = COALESCE(exclude_weekly_non_working_days, TRUE),
    affects_balance = COALESCE(affects_balance, TRUE),
    unit_type = COALESCE(unit_type, 'DAYS'),
    requires_reason = COALESCE(requires_reason, FALSE),
    requires_attachment = COALESCE(requires_attachment, FALSE);

ALTER TABLE leave_request_types ALTER COLUMN calculation_mode SET DEFAULT 'BUSINESS_DAYS';
ALTER TABLE leave_request_types ALTER COLUMN calculation_mode SET NOT NULL;
ALTER TABLE leave_request_types ALTER COLUMN exclude_holidays SET DEFAULT TRUE;
ALTER TABLE leave_request_types ALTER COLUMN exclude_holidays SET NOT NULL;
ALTER TABLE leave_request_types ALTER COLUMN exclude_weekly_non_working_days SET DEFAULT TRUE;
ALTER TABLE leave_request_types ALTER COLUMN exclude_weekly_non_working_days SET NOT NULL;
ALTER TABLE leave_request_types ALTER COLUMN affects_balance SET DEFAULT TRUE;
ALTER TABLE leave_request_types ALTER COLUMN affects_balance SET NOT NULL;
ALTER TABLE leave_request_types ALTER COLUMN unit_type SET DEFAULT 'DAYS';
ALTER TABLE leave_request_types ALTER COLUMN unit_type SET NOT NULL;
ALTER TABLE leave_request_types ALTER COLUMN requires_reason SET DEFAULT FALSE;
ALTER TABLE leave_request_types ALTER COLUMN requires_reason SET NOT NULL;
ALTER TABLE leave_request_types ALTER COLUMN requires_attachment SET DEFAULT FALSE;
ALTER TABLE leave_request_types ALTER COLUMN requires_attachment SET NOT NULL;

ALTER TABLE leave_request_types
    ADD CONSTRAINT ck_leave_request_types_calculation_mode
        CHECK (calculation_mode IN ('BUSINESS_DAYS', 'CALENDAR_DAYS'));

ALTER TABLE leave_request_types
    ADD CONSTRAINT ck_leave_request_types_unit_type
        CHECK (unit_type IN ('DAYS', 'HOURS', 'HALF_DAY'));
