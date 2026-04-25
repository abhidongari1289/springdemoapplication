package com.familyleague.player.entity;

import com.familyleague.common.audit.AuditableEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "player", uniqueConstraints = @UniqueConstraint(name = "uk_player_code", columnNames = "player_code"))
public class Player extends AuditableEntity {

	@Column(name = "player_code", nullable = false, length = 100)
	private String playerCode;

	@Column(name = "player_name", nullable = false, length = 150)
	private String playerName;

	@Column(name = "playing_role", length = 100)
	private String playingRole;

	@Column(name = "photo_url", length = 500)
	private String photoUrl;

	@Column(name = "active", nullable = false)
	private boolean active = true;

	public Player() {
	}

	public Player(String playerCode, String playerName, String playingRole) {
		this.playerCode = playerCode;
		this.playerName = playerName;
		this.playingRole = playingRole;
		this.active = true;
	}

	public String getPlayerCode() {
		return playerCode;
	}

	public void setPlayerCode(String playerCode) {
		this.playerCode = playerCode;
	}

	public String getPlayerName() {
		return playerName;
	}

	public void setPlayerName(String playerName) {
		this.playerName = playerName;
	}

	public String getPlayingRole() {
		return playingRole;
	}

	public void setPlayingRole(String playingRole) {
		this.playingRole = playingRole;
	}

	public String getPhotoUrl() {
		return photoUrl;
	}

	public void setPhotoUrl(String photoUrl) {
		this.photoUrl = photoUrl;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}
}
