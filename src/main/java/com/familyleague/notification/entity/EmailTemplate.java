package com.familyleague.notification.entity;

import com.familyleague.common.audit.AuditableEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "email_template", uniqueConstraints = @UniqueConstraint(name = "uk_email_template_code", columnNames = "template_code"))
public class EmailTemplate extends AuditableEntity {

	@Column(name = "template_code", nullable = false, length = 100)
	private String templateCode;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "event_type_id", nullable = false)
	private NotificationEventType eventType;

	@Column(name = "subject", nullable = false, length = 250)
	private String subject;

	@Column(name = "body", nullable = false, length = 4000)
	private String body;

	@Column(name = "active", nullable = false)
	private boolean active = true;

	public EmailTemplate() {
	}

	public EmailTemplate(String templateCode, NotificationEventType eventType, String subject, String body) {
		this.templateCode = templateCode;
		this.eventType = eventType;
		this.subject = subject;
		this.body = body;
		this.active = true;
	}

	public String getTemplateCode() {
		return templateCode;
	}

	public void setTemplateCode(String templateCode) {
		this.templateCode = templateCode;
	}

	public NotificationEventType getEventType() {
		return eventType;
	}

	public void setEventType(NotificationEventType eventType) {
		this.eventType = eventType;
	}

	public String getSubject() {
		return subject;
	}

	public void setSubject(String subject) {
		this.subject = subject;
	}

	public String getBody() {
		return body;
	}

	public void setBody(String body) {
		this.body = body;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}
}
