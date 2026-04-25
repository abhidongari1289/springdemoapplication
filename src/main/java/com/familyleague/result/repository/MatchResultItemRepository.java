package com.familyleague.result.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.familyleague.result.entity.MatchResult;
import com.familyleague.result.entity.MatchResultItem;

public interface MatchResultItemRepository extends JpaRepository<MatchResultItem, Long> {

	@Query("SELECT mri FROM MatchResultItem mri WHERE mri.matchResult = :matchResult AND mri.deleted = false")
	List<MatchResultItem> findByMatchResult(MatchResult matchResult);

	@Modifying
	@Query(value = "DELETE FROM match_result_item WHERE match_result_id = :#{#matchResult.id}", nativeQuery = true)
	void deleteByMatchResult(MatchResult matchResult);
}
