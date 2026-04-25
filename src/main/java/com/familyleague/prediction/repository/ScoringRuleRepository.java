package com.familyleague.prediction.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.familyleague.prediction.entity.PredictionType;
import com.familyleague.prediction.entity.ScoringRule;

public interface ScoringRuleRepository extends JpaRepository<ScoringRule, Long> {

	boolean existsByPredictionTypeAndEvaluatorCode(PredictionType predictionType, String evaluatorCode);
}
