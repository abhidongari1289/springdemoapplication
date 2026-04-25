package com.familyleague.lookup.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.familyleague.lookup.entity.LookupValue;

public interface LookupValueRepository extends JpaRepository<LookupValue, Long> {

	Optional<LookupValue> findByLookupKey(String lookupKey);

	List<LookupValue> findByLookupTypeTypeCodeAndActiveTrueOrderBySortOrderAsc(String typeCode);
}
