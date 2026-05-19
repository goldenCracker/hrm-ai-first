ALTER TABLE leave_requests ADD COLUMN duration_mode VARCHAR(50);
ALTER TABLE leave_requests ADD COLUMN half_day_period VARCHAR(50);
ALTER TABLE leave_requests ADD COLUMN start_time TIME;
ALTER TABLE leave_requests ADD COLUMN end_time TIME;
ALTER TABLE leave_requests ADD COLUMN duration_hours NUMERIC(6, 2);

UPDATE leave_requests
SET duration_mode = COALESCE(duration_mode, 'FULL_DAY');

ALTER TABLE leave_requests ALTER COLUMN duration_mode SET DEFAULT 'FULL_DAY';
ALTER TABLE leave_requests ALTER COLUMN duration_mode SET NOT NULL;

ALTER TABLE leave_requests
    ADD CONSTRAINT ck_leave_requests_duration_mode
        CHECK (duration_mode IN ('FULL_DAY', 'HALF_DAY', 'HOURLY'));

ALTER TABLE leave_requests
    ADD CONSTRAINT ck_leave_requests_half_day_period
        CHECK (half_day_period IS NULL OR half_day_period IN ('AM', 'PM'));

ALTER TABLE leave_requests
    ADD CONSTRAINT ck_leave_requests_duration_hours
        CHECK (duration_hours IS NULL OR duration_hours >= 0);
