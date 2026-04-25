package com.familyleague.prediction.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.familyleague.prediction.entity.MatchPrediction;
import com.familyleague.prediction.entity.MatchPredictionItem;

public interface MatchPredictionItemRepository extends JpaRepository<MatchPredictionItem, Long> {

	List<MatchPredictionItem> findByMatchPrediction(MatchPrediction matchPrediction);

	void deleteByMatchPrediction(MatchPrediction matchPrediction);
}
