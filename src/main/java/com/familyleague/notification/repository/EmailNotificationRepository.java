package com.familyleague.notification.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.familyleague.notification.entity.EmailNotification;

public interface EmailNotificationRepository extends JpaRepository<EmailNotification, Long> {

	List<EmailNotification> findByStatusOrderByScheduledAtAsc(String status);

	List<EmailNotification> findByStatusAndRetryCountLessThan(String status, int maxRetries);
}
