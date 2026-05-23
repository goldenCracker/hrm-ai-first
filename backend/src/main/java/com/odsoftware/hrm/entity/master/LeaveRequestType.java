package com.odsoftware.hrm.entity.master;

import com.odsoftware.hrm.entity.common.LocalizedTenantMasterEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "leave_request_types", uniqueConstraints = @UniqueConstraint(name = "uk_leave_request_types_tenant_code", columnNames = {"tenant_id", "code"}))
public class LeaveRequestType extends LocalizedTenantMasterEntity {

	@NotNull
	@Enumerated(EnumType.STRING)
	@Column(name = "calculation_mode", nullable = false, length = 50)
	private LeaveRequestCalculationMode calculationMode = LeaveRequestCalculationMode.BUSINESS_DAYS;

	@NotNull
	@Column(name = "exclude_holidays", nullable = false)
	private Boolean excludeHolidays = true;

	@NotNull
	@Column(name = "exclude_weekly_non_working_days", nullable = false)
	private Boolean excludeWeeklyNonWorkingDays = true;

	@NotNull
	@Column(name = "affects_balance", nullable = false)
	private Boolean affectsBalance = true;

	@NotNull
	@Enumerated(EnumType.STRING)
	@Column(name = "unit_type", nullable = false, length = 50)
	private LeaveRequestUnitType unitType = LeaveRequestUnitType.DAYS;

	@NotNull
	@Column(name = "requires_reason", nullable = false)
	private Boolean requiresReason = false;

	@NotNull
	@Column(name = "requires_attachment", nullable = false)
	private Boolean requiresAttachment = false;

	@NotNull
	@Column(name = "requires_approval", nullable = false)
	private Boolean requiresApproval = true;

	public LeaveRequestCalculationMode getCalculationMode() {
		return calculationMode;
	}

	public void setCalculationMode(LeaveRequestCalculationMode calculationMode) {
		this.calculationMode = calculationMode;
	}

	public Boolean getExcludeHolidays() {
		return excludeHolidays;
	}

	public void setExcludeHolidays(Boolean excludeHolidays) {
		this.excludeHolidays = excludeHolidays;
	}

	public Boolean getExcludeWeeklyNonWorkingDays() {
		return excludeWeeklyNonWorkingDays;
	}

	public void setExcludeWeeklyNonWorkingDays(Boolean excludeWeeklyNonWorkingDays) {
		this.excludeWeeklyNonWorkingDays = excludeWeeklyNonWorkingDays;
	}

	public Boolean getAffectsBalance() {
		return affectsBalance;
	}

	public void setAffectsBalance(Boolean affectsBalance) {
		this.affectsBalance = affectsBalance;
	}

	public LeaveRequestUnitType getUnitType() {
		return unitType;
	}

	public void setUnitType(LeaveRequestUnitType unitType) {
		this.unitType = unitType;
	}

	public Boolean getRequiresReason() {
		return requiresReason;
	}

	public void setRequiresReason(Boolean requiresReason) {
		this.requiresReason = requiresReason;
	}

	public Boolean getRequiresAttachment() {
		return requiresAttachment;
	}

	public void setRequiresAttachment(Boolean requiresAttachment) {
		this.requiresAttachment = requiresAttachment;
	}

	public Boolean getRequiresApproval() {
		return requiresApproval;
	}

	public void setRequiresApproval(Boolean requiresApproval) {
		this.requiresApproval = requiresApproval;
	}
}
