package com.familyleague.notification.entity;

import java.time.Instant;

import com.familyleague.common.audit.AuditableEntity;
import com.familyleague.user.entity.AppUser;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "email_notification")
public class EmailNotification extends AuditableEntity {

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "recipient_user_id")
	private AppUser recipient;

	@Column(name = "recipient_email", nullable = false, length = 200)
	private String recipientEmail;

	@Column(name = "subject", nullable = false, length = 300)
	private String subject;

	@Column(name = "body_text", columnDefinition = "TEXT")
	private String bodyText;

	@Column(name = "status", nullable = false, length = 50)
	private String status = "PENDING";

	@Column(name = "event_type", length = 100)
	private String eventType;

	@Column(name = "reference_id")
	private Long referenceId;

	@Column(name = "scheduled_at")
	private Instant scheduledAt;

	@Column(name = "sent_at")
	private Instant sentAt;

	@Column(name = "retry_count", nullable = false)
	private Integer retryCount = 0;

	@Column(name = "error_message", length = 500)
	private String errorMessage;

	public EmailNotification() {}

	public AppUser getRecipient() { return recipient; }
	public void setRecipient(AppUser recipient) { this.recipient = recipient; }

	public String getRecipientEmail() { return recipientEmail; }
	public void setRecipientEmail(String recipientEmail) { this.recipientEmail = recipientEmail; }

	public String getSubject() { return subject; }
	public void setSubject(String subject) { this.subject = subject; }

	public String getBodyText() { return bodyText; }
	public void setBodyText(String bodyText) { this.bodyText = bodyText; }

	public String getStatus() { return status; }
	public void setStatus(String status) { this.status = status; }

	public String getEventType() { return eventType; }
	public void setEventType(String eventType) { this.eventType = eventType; }

	public Long getReferenceId() { return referenceId; }
	public void setReferenceId(Long referenceId) { this.referenceId = referenceId; }

	public Instant getScheduledAt() { return scheduledAt; }
	public void setScheduledAt(Instant scheduledAt) { this.scheduledAt = scheduledAt; }

	public Instant getSentAt() { return sentAt; }
	public void setSentAt(Instant sentAt) { this.sentAt = sentAt; }

	public Integer getRetryCount() { return retryCount; }
	public void setRetryCount(Integer retryCount) { this.retryCount = retryCount; }

	public String getErrorMessage() { return errorMessage; }
	public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
}
