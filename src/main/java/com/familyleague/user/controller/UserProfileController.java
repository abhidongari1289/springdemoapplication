package com.familyleague.user.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.familyleague.common.exception.ResourceNotFoundException;
import com.familyleague.common.response.ApiResponse;
import com.familyleague.user.dto.UpdateProfileRequest;
import com.familyleague.user.dto.UserProfileResponse;
import com.familyleague.user.entity.AppUser;
import com.familyleague.user.repository.UserRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/me")
@Tag(name = "0. My Profile", description = "View and update your own profile")
public class UserProfileController {

	private final UserRepository userRepository;

	public UserProfileController(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@GetMapping
	@Operation(summary = "Get your profile")
	public ResponseEntity<ApiResponse<UserProfileResponse>> getProfile(
			@AuthenticationPrincipal UserDetails userDetails) {
		AppUser user = loadUser(userDetails.getUsername());
		return ResponseEntity.ok(ApiResponse.ok(UserProfileResponse.from(user)));
	}

	@PutMapping
	@Operation(summary = "Update display name and avatar name")
	public ResponseEntity<ApiResponse<UserProfileResponse>> updateProfile(
			@AuthenticationPrincipal UserDetails userDetails,
			@Valid @RequestBody UpdateProfileRequest request) {
		AppUser user = loadUser(userDetails.getUsername());
		user.setDisplayName(request.getDisplayName());
		if (request.getAvatarName() != null) {
			user.setAvatarName(request.getAvatarName());
		}
		AppUser saved = userRepository.save(user);
		return ResponseEntity.ok(ApiResponse.ok("Profile updated.", UserProfileResponse.from(saved)));
	}

	private AppUser loadUser(String email) {
		return userRepository.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
	}
}
