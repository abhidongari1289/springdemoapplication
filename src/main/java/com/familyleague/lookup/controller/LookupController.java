package com.familyleague.lookup.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.familyleague.common.response.ApiResponse;
import com.familyleague.lookup.dto.LookupValueResponse;
import com.familyleague.lookup.repository.LookupValueRepository;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/lookups")
@Tag(name = "10. Lookup", description = "Reference / master data values")
public class LookupController {

	private final LookupValueRepository lookupValueRepository;

	public LookupController(LookupValueRepository lookupValueRepository) {
		this.lookupValueRepository = lookupValueRepository;
	}

	@GetMapping("/{lookupType}")
	public ResponseEntity<ApiResponse<List<LookupValueResponse>>> getByType(@PathVariable String lookupType) {
		List<LookupValueResponse> values = lookupValueRepository
				.findByLookupTypeTypeCodeAndActiveTrueOrderBySortOrderAsc(lookupType.toUpperCase())
				.stream()
				.map(LookupValueResponse::from)
				.toList();
		return ResponseEntity.ok(ApiResponse.ok(values));
	}
}
