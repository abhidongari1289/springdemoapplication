package com.familyleague.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterRequest {

	@NotBlank(message = "Email is required.")
	@Email(message = "Email must be a valid email address.")
	@Size(max = 150, message = "Email must not exceed 150 characters.")
	private String email;

	@NotBlank(message = "Password is required.")
	@Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters.")
	private String password;

	@NotBlank(message = "Display name is required.")
	@Size(min = 2, max = 150, message = "Display name must be between 2 and 150 characters.")
	private String displayName;

	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }

	public String getPassword() { return password; }
	public void setPassword(String password) { this.password = password; }

	public String getDisplayName() { return displayName; }
	public void setDisplayName(String displayName) { this.displayName = displayName; }
}
