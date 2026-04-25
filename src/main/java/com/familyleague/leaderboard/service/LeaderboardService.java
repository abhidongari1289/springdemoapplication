package com.familyleague.leaderboard.service;

import com.familyleague.season.entity.Season;

public interface LeaderboardService {

	void recalculate(Season season);
}
