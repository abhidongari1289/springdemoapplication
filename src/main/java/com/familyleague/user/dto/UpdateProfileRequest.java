package com.familyleague.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UpdateProfileRequest {

	@NotBlank(message = "Display name is required.")
	@Size(min = 2, max = 100, message = "Display name must be 2-100 characters.")
	private String displayName;

	@Size(max = 200, message = "Avatar name must be max 200 characters.")
	private String avatarName;

	public String getDisplayName() { return displayName; }
	public void setDisplayName(String displayName) { this.displayName = displayName; }

	public String getAvatarName() { return avatarName; }
	public void setAvatarName(String avatarName) { this.avatarName = avatarName; }
}
