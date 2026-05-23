package com.odsoftware.hrm.entity.common;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.validation.constraints.Size;

@MappedSuperclass
public abstract class LocalizedTenantMasterEntity extends BaseTenantMasterEntity {

	@Size(max = 100)
	@Column(name = "name_it", length = 100)
	private String nameIt;

	@Size(max = 100)
	@Column(name = "name_fr", length = 100)
	private String nameFr;

	@Size(max = 100)
	@Column(name = "name_en", length = 100)
	private String nameEn;

	public String getNameIt() {
		return nameIt;
	}

	public void setNameIt(String nameIt) {
		this.nameIt = nameIt;
	}

	public String getNameFr() {
		return nameFr;
	}

	public void setNameFr(String nameFr) {
		this.nameFr = nameFr;
	}

	public String getNameEn() {
		return nameEn;
	}

	public void setNameEn(String nameEn) {
		this.nameEn = nameEn;
	}
}
