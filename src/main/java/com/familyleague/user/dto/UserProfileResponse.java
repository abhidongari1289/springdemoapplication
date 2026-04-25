package com.familyleague.user.dto;

import com.familyleague.user.entity.AppUser;

public class UserProfileResponse {

	private Long id;
	private String email;
	private String displayName;
	private String avatarName;

	private UserProfileResponse() {}

	public static UserProfileResponse from(AppUser user) {
		UserProfileResponse r = new UserProfileResponse();
		r.id = user.getId();
		r.email = user.getEmail();
		r.displayName = user.getDisplayName();
		r.avatarName = user.getAvatarName();
		return r;
	}

	public Long getId() { return id; }
	public String getEmail() { return email; }
	public String getDisplayName() { return displayName; }
	public String getAvatarName() { return avatarName; }
}
