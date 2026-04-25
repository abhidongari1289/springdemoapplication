package com.familyleague.notification.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.familyleague.common.response.ApiResponse;
import com.familyleague.notification.dto.BulkNotifyRequest;
import com.familyleague.notification.service.NotificationService;
import com.familyleague.user.entity.AppUser;
import com.familyleague.user.repository.UserRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/notifications")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "11. Notification (Admin)", description = "Bulk communicate to users — ADMIN only")
public class NotificationController {

	private final NotificationService notificationService;
	private final UserRepository userRepository;

	public NotificationController(NotificationService notificationService, UserRepository userRepository) {
		this.notificationService = notificationService;
		this.userRepository = userRepository;
	}

	@PostMapping("/bulk")
	@Operation(summary = "Queue a custom email to selected users (or all if userIds is empty)")
	public ResponseEntity<ApiResponse<Void>> bulkNotify(@Valid @RequestBody BulkNotifyRequest request) {
		List<AppUser> targets;
		if (request.getUserIds() == null || request.getUserIds().isEmpty()) {
			targets = userRepository.findAllActive();
		} else {
			targets = userRepository.findAllById(request.getUserIds());
		}

		targets.forEach(user -> notificationService.queueBulkNotification(
				user, request.getSubject(), request.getBody(), request.getEventType()));

		return ResponseEntity.ok(ApiResponse.ok(
				"Queued " + targets.size() + " notifications.", null));
	}
}
