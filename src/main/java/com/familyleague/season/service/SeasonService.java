package com.familyleague.season.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.familyleague.season.dto.CreateSeasonRequest;
import com.familyleague.season.dto.SeasonResponse;

public interface SeasonService {

	SeasonResponse create(CreateSeasonRequest request);

	List<SeasonResponse> findAll();

	Page<SeasonResponse> findAll(Pageable pageable);

	SeasonResponse findById(Long id);

	SeasonResponse closeSeason(Long id);
}
