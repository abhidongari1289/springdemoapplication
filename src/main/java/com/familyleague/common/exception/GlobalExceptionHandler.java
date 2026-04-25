package com.familyleague.common.exception;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ApiError> handleNotFound(ResourceNotFoundException ex, WebRequest request) {
		return error(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", ex.getMessage(), request, List.of());
	}

	@ExceptionHandler(DuplicateResourceException.class)
	public ResponseEntity<ApiError> handleDuplicate(DuplicateResourceException ex, WebRequest request) {
		return error(HttpStatus.CONFLICT, "DUPLICATE_RESOURCE", ex.getMessage(), request, List.of());
	}

	@ExceptionHandler(PredictionLockedException.class)
	public ResponseEntity<ApiError> handleLocked(PredictionLockedException ex, WebRequest request) {
		return error(HttpStatus.UNPROCESSABLE_ENTITY, "PREDICTION_LOCKED", ex.getMessage(), request, List.of());
	}

	@ExceptionHandler(SeasonClosedException.class)
	public ResponseEntity<ApiError> handleSeasonClosed(SeasonClosedException ex, WebRequest request) {
		return error(HttpStatus.UNPROCESSABLE_ENTITY, "SEASON_CLOSED", ex.getMessage(), request, List.of());
	}

	@ExceptionHandler(ForbiddenException.class)
	public ResponseEntity<ApiError> handleForbidden(ForbiddenException ex, WebRequest request) {
		return error(HttpStatus.FORBIDDEN, "FORBIDDEN", ex.getMessage(), request, List.of());
	}

	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ApiError> handleAccessDenied(AccessDeniedException ex, WebRequest request) {
		return error(HttpStatus.FORBIDDEN, "FORBIDDEN", "You do not have permission to perform this action.", request, List.of());
	}

	@ExceptionHandler(BadCredentialsException.class)
	public ResponseEntity<ApiError> handleBadCredentials(BadCredentialsException ex, WebRequest request) {
		return error(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "Invalid email or password.", request, List.of());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex, WebRequest request) {
		List<String> details = ex.getBindingResult().getFieldErrors().stream()
				.map(FieldError::getDefaultMessage)
				.toList();
		return error(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", "Request validation failed.", request, details);
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ApiError> handleDataIntegrity(DataIntegrityViolationException ex, WebRequest request) {
		log.error("Data integrity violation: {}", ex.getMostSpecificCause().getMessage());
		return error(HttpStatus.CONFLICT, "DATA_INTEGRITY_VIOLATION",
				"A data constraint was violated. Please check your input.", request, List.of());
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiError> handleAll(Exception ex, WebRequest request) {
		log.error("Unhandled exception at {}: {}", request.getDescription(false), ex.getMessage(), ex);
		return error(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_SERVER_ERROR",
				"Something went wrong. Please contact support with the traceId.", request, List.of());
	}

	private ResponseEntity<ApiError> error(HttpStatus status, String errorCode, String message,
			WebRequest request, List<String> details) {
		String path = request.getDescription(false).replace("uri=", "");
		String traceId = UUID.randomUUID().toString();
		log.warn("API error [{}] traceId={} path={} message={}", errorCode, traceId, path, message);
		ApiError body = new ApiError(Instant.now(), traceId, status.value(), errorCode, message, path, details);
		return ResponseEntity.status(status).body(body);
	}
}
