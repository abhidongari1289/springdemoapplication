package com.familyleague.notification.dto;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public class BulkNotifyRequest {

	/** List of user IDs to notify. If empty, all users are notified. */
	private List<Long> userIds;

	@NotBlank(message = "Subject is required.")
	@Size(max = 300, message = "Subject must be max 300 characters.")
	private String subject;

	@NotBlank(message = "Message body is required.")
	private String body;

	@NotBlank(message = "eventType is required.")
	@Size(max = 100, message = "eventType must be max 100 characters.")
	private String eventType;

	public List<Long> getUserIds() { return userIds; }
	public void setUserIds(List<Long> userIds) { this.userIds = userIds; }

	public String getSubject() { return subject; }
	public void setSubject(String subject) { this.subject = subject; }

	public String getBody() { return body; }
	public void setBody(String body) { this.body = body; }

	public String getEventType() { return eventType; }
	public void setEventType(String eventType) { this.eventType = eventType; }
}
