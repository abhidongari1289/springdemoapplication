package com.familyleague.prediction.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.familyleague.prediction.entity.LockRule;

public interface LockRuleRepository extends JpaRepository<LockRule, Long> {

	Optional<LockRule> findByPredictionScopeAndPredictionTypeIsNull(String predictionScope);
}
