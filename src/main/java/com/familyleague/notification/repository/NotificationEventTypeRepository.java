package com.familyleague.notification.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.familyleague.notification.entity.NotificationEventType;

public interface NotificationEventTypeRepository extends JpaRepository<NotificationEventType, Long> {

	Optional<NotificationEventType> findByCode(String code);
}
