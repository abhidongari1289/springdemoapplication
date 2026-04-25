package com.familyleague.lookup.entity;

import com.familyleague.common.audit.AuditableEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "lookup_type", uniqueConstraints = @UniqueConstraint(name = "uk_lookup_type_code", columnNames = "type_code"))
public class LookupType extends AuditableEntity {

	@Column(name = "type_code", nullable = false, length = 100)
	private String typeCode;

	@Column(name = "type_name", nullable = false, length = 150)
	private String typeName;

	@Column(name = "description", length = 500)
	private String description;

	@Column(name = "active", nullable = false)
	private boolean active = true;

	public LookupType() {
	}

	public LookupType(String typeCode, String typeName, String description) {
		this.typeCode = typeCode;
		this.typeName = typeName;
		this.description = description;
		this.active = true;
	}

	public String getTypeCode() {
		return typeCode;
	}

	public void setTypeCode(String typeCode) {
		this.typeCode = typeCode;
	}

	public String getTypeName() {
		return typeName;
	}

	public void setTypeName(String typeName) {
		this.typeName = typeName;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}
}
