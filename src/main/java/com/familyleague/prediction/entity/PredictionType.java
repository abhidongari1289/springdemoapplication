package com.familyleague.prediction.entity;

import com.familyleague.common.audit.AuditableEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "prediction_type", uniqueConstraints = @UniqueConstraint(name = "uk_prediction_type_code", columnNames = "code"))
public class PredictionType extends AuditableEntity {

	@Column(name = "code", nullable = false, length = 100)
	private String code;

	@Column(name = "name", nullable = false, length = 150)
	private String name;

	@Column(name = "scope", nullable = false, length = 50)
	private String scope;

	@Column(name = "value_type", nullable = false, length = 50)
	private String valueType;

	@Column(name = "active", nullable = false)
	private boolean active = true;

	public PredictionType() {
	}

	public PredictionType(String code, String name, String scope, String valueType) {
		this.code = code;
		this.name = name;
		this.scope = scope;
		this.valueType = valueType;
		this.active = true;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getScope() {
		return scope;
	}

	public void setScope(String scope) {
		this.scope = scope;
	}

	public String getValueType() {
		return valueType;
	}

	public void setValueType(String valueType) {
		this.valueType = valueType;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}
}
