package com.familyleague.notification.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.familyleague.notification.service.NotificationService;

@Component
public class NotificationScheduler {

	private static final Logger log = LoggerFactory.getLogger(NotificationScheduler.class);

	private final NotificationService notificationService;

	public NotificationScheduler(NotificationService notificationService) {
		this.notificationService = notificationService;
	}

	@Scheduled(fixedDelayString = "${app.notification.send-interval-ms:60000}")
	public void processPendingNotifications() {
		log.debug("Scheduler: processing pending notifications");
		notificationService.sendPending();
	}

	@Scheduled(fixedDelayString = "${app.notification.retry-interval-ms:300000}")
	public void retryFailedNotifications() {
		log.debug("Scheduler: retrying failed notifications");
		notificationService.retryFailed();
	}
}
