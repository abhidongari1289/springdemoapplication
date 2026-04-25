package com.familyleague.lookup.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.familyleague.lookup.entity.LookupType;

public interface LookupTypeRepository extends JpaRepository<LookupType, Long> {

	Optional<LookupType> findByTypeCode(String typeCode);
}
