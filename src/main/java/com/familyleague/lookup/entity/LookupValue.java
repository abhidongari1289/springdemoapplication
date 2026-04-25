package com.familyleague.lookup.entity;

import com.familyleague.common.audit.AuditableEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "lookup_value", uniqueConstraints = {
		@UniqueConstraint(name = "uk_lookup_value_key", columnNames = "lookup_key"),
		@UniqueConstraint(name = "uk_lookup_value_type_value", columnNames = { "lookup_type_id", "lookup_value" }) })
public class LookupValue extends AuditableEntity {

	@Column(name = "lookup_key", nullable = false, length = 150)
	private String lookupKey;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "lookup_type_id", nullable = false)
	private LookupType lookupType;

	@Column(name = "lookup_value", nullable = false, length = 100)
	private String lookupValue;

	@Column(name = "display_name", nullable = false, length = 150)
	private String displayName;

	@Column(name = "description", length = 500)
	private String description;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "parent_lookup_id")
	private LookupValue parentLookup;

	@Column(name = "sort_order")
	private Integer sortOrder;

	@Column(name = "active", nullable = false)
	private boolean active = true;

	public LookupValue() {
	}

	public LookupValue(String lookupKey, LookupType lookupType, String lookupValue, String displayName,
			String description, Integer sortOrder) {
		this.lookupKey = lookupKey;
		this.lookupType = lookupType;
		this.lookupValue = lookupValue;
		this.displayName = displayName;
		this.description = description;
		this.sortOrder = sortOrder;
		this.active = true;
	}

	public String getLookupKey() {
		return lookupKey;
	}

	public void setLookupKey(String lookupKey) {
		this.lookupKey = lookupKey;
	}

	public LookupType getLookupType() {
		return lookupType;
	}

	public void setLookupType(LookupType lookupType) {
		this.lookupType = lookupType;
	}

	public String getLookupValue() {
		return lookupValue;
	}

	public void setLookupValue(String lookupValue) {
		this.lookupValue = lookupValue;
	}

	public String getDisplayName() {
		return displayName;
	}

	public void setDisplayName(String displayName) {
		this.displayName = displayName;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public LookupValue getParentLookup() {
		return parentLookup;
	}

	public void setParentLookup(LookupValue parentLookup) {
		this.parentLookup = parentLookup;
	}

	public Integer getSortOrder() {
		return sortOrder;
	}

	public void setSortOrder(Integer sortOrder) {
		this.sortOrder = sortOrder;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}
}
