package com.familyleague.security.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.familyleague.security.entity.Role;

public interface RoleRepository extends JpaRepository<Role, Long> {

	Optional<Role> findByCode(String code);
}
