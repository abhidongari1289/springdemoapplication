package com.familyleague.notification.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.familyleague.notification.entity.JobExecution;

public interface JobExecutionRepository extends JpaRepository<JobExecution, Long> {
}
