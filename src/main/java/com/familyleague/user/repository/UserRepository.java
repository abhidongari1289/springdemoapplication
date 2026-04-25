package com.familyleague.user.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.familyleague.user.entity.AppUser;

public interface UserRepository extends JpaRepository<AppUser, Long> {

	Optional<AppUser> findByEmail(String email);

	@Query("SELECT u FROM AppUser u WHERE u.deleted = false")
	List<AppUser> findAllActive();
}
