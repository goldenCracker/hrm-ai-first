package com.odsoftware.hrm.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "hrm.documents")
public class DocumentStorageProperties {

	private String storageRoot = "./var/hrm-documents";

	public String getStorageRoot() {
		return storageRoot;
	}

	public void setStorageRoot(String storageRoot) {
		this.storageRoot = storageRoot;
	}
}
