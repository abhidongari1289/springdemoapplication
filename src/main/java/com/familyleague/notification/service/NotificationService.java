package com.familyleague.notification.service;

import com.familyleague.user.entity.AppUser;

public interface NotificationService {

	void queuePredictionReminder(AppUser user, Long matchId, String matchInfo);

	void queueResultPublishedAlert(AppUser adminUser, Long matchId, String matchInfo);

	void queueBulkNotification(AppUser recipient, String subject, String body, String eventType);

	void sendPending();

	void retryFailed();
}
