alter table user_accounts
	add constraint uk_user_accounts_employee unique (employee_id);
