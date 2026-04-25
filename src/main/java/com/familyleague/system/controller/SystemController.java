package com.familyleague.system.controller;

import java.time.Instant;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.familyleague.system.dto.SystemHealthResponse;
import com.familyleague.system.dto.SystemInfoResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/system")
@Tag(name = "System", description = "System health and documentation helper APIs")
public class SystemController {

	@GetMapping("/health")
	@Operation(summary = "Check API health", description = "Returns a lightweight status response to verify that the backend is running.")
	public SystemHealthResponse health() {
		return new SystemHealthResponse("UP", "family-league", Instant.now());
	}

	@GetMapping("/info")
	@Operation(summary = "Get application info", description = "Returns basic local runtime information and the Swagger UI URL.")
	public SystemInfoResponse info() {
		return new SystemInfoResponse("family-league", "1.0.0", "PostgreSQL/familyleague",
				"http://localhost:8080/swagger-ui.html");
	}
}
