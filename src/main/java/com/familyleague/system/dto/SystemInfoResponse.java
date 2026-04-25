package com.familyleague.system.dto;

public record SystemInfoResponse(
		String application,
		String version,
		String database,
		String documentationUrl) {
}
