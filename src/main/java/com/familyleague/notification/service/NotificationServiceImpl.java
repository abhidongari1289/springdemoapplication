package com.familyleague.notification.service;

import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.familyleague.notification.entity.EmailNotification;
import com.familyleague.notification.repository.EmailNotificationRepository;
import com.familyleague.user.entity.AppUser;

@Service
public class NotificationServiceImpl implements NotificationService {

	private static final Logger log = LoggerFactory.getLogger(NotificationServiceImpl.class);
	private static final int MAX_RETRIES = 3;

	private final EmailNotificationRepository emailNotificationRepository;

	public NotificationServiceImpl(EmailNotificationRepository emailNotificationRepository) {
		this.emailNotificationRepository = emailNotificationRepository;
	}

	@Override
	@Transactional
	public void queuePredictionReminder(AppUser user, Long matchId, String matchInfo) {
		EmailNotification notification = new EmailNotification();
		notification.setRecipient(user);
		notification.setRecipientEmail(user.getEmail());
		notification.setSubject("Reminder: Submit your prediction for " + matchInfo);
		notification.setBodyText("Don't forget to submit your match prediction for: " + matchInfo);
		notification.setEventType("PREDICTION_REMINDER");
		notification.setReferenceId(matchId);
		notification.setScheduledAt(Instant.now());
		notification.setStatus("PENDING");
		emailNotificationRepository.save(notification);
		log.debug("Queued prediction reminder for user {} match {}", user.getEmail(), matchId);
	}

	@Override
	@Transactional
	public void queueResultPublishedAlert(AppUser adminUser, Long matchId, String matchInfo) {
		EmailNotification notification = new EmailNotification();
		notification.setRecipient(adminUser);
		notification.setRecipientEmail(adminUser.getEmail());
		notification.setSubject("[Family League] Result Published: " + matchInfo);
		notification.setBodyText("The result for " + matchInfo + " has been published. Please verify and close if correct.");
		notification.setEventType("RESULT_PUBLISHED");
		notification.setReferenceId(matchId);
		notification.setScheduledAt(Instant.now());
		notification.setStatus("PENDING");
		emailNotificationRepository.save(notification);
		log.debug("Queued result-published alert for admin {} match {}", adminUser.getEmail(), matchId);
	}

	@Override
	@Transactional
	public void queueBulkNotification(AppUser recipient, String subject, String body, String eventType) {
		EmailNotification notification = new EmailNotification();
		notification.setRecipient(recipient);
		notification.setRecipientEmail(recipient.getEmail());
		notification.setSubject(subject);
		notification.setBodyText(body);
		notification.setEventType(eventType);
		notification.setScheduledAt(Instant.now());
		notification.setStatus("PENDING");
		emailNotificationRepository.save(notification);
		log.debug("Queued bulk notification for user {}", recipient.getEmail());
	}

	@Override
	@Transactional
	public void sendPending() {
		List<EmailNotification> pending = emailNotificationRepository.findByStatusOrderByScheduledAtAsc("PENDING");
		log.info("Processing {} pending notifications", pending.size());
		for (EmailNotification n : pending) {
			trySend(n);
		}
	}

	@Override
	@Transactional
	public void retryFailed() {
		List<EmailNotification> failed = emailNotificationRepository
				.findByStatusAndRetryCountLessThan("FAILED", MAX_RETRIES);
		log.info("Retrying {} failed notifications", failed.size());
		for (EmailNotification n : failed) {
			trySend(n);
		}
	}

	private void trySend(EmailNotification notification) {
		try {
			// Stub: log email instead of actually sending
			log.info("[EMAIL STUB] To: {} | Subject: {}", notification.getRecipientEmail(),
					notification.getSubject());
			notification.setStatus("SENT");
			notification.setSentAt(Instant.now());
		} catch (Exception e) {
			notification.setRetryCount(notification.getRetryCount() + 1);
			notification.setErrorMessage(e.getMessage());
			if (notification.getRetryCount() >= MAX_RETRIES) {
				notification.setStatus("FAILED_PERMANENT");
			} else {
				notification.setStatus("FAILED");
			}
			log.error("Failed to send notification id={}: {}", notification.getId(), e.getMessage());
		}
		emailNotificationRepository.save(notification);
	}
}
