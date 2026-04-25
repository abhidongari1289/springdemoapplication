package com.familyleague.common.exception;

import java.time.Instant;
import java.util.List;

public class ApiError {

	private Instant timestamp;
	private String traceId;
	private int status;
	private String errorCode;
	private String message;
	private String path;
	private List<String> details;

	public ApiError(Instant timestamp, String traceId, int status, String errorCode,
			String message, String path, List<String> details) {
		this.timestamp = timestamp;
		this.traceId = traceId;
		this.status = status;
		this.errorCode = errorCode;
		this.message = message;
		this.path = path;
		this.details = details;
	}

	public Instant getTimestamp() { return timestamp; }
	public String getTraceId() { return traceId; }
	public int getStatus() { return status; }
	public String getErrorCode() { return errorCode; }
	public String getMessage() { return message; }
	public String getPath() { return path; }
	public List<String> getDetails() { return details; }
}
