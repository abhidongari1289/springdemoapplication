package com.familyleague.auth.dto;

import java.util.Set;

public class AuthResponse {

	private String token;
	private String email;
	private String displayName;
	private Set<String> roles;

	public AuthResponse(String token, String email, String displayName, Set<String> roles) {
		this.token = token;
		this.email = email;
		this.displayName = displayName;
		this.roles = roles;
	}

	public String getToken() { return token; }
	public String getEmail() { return email; }
	public String getDisplayName() { return displayName; }
	public Set<String> getRoles() { return roles; }
}
