package com.familyleague.notification.entity;

import java.time.Instant;

import com.familyleague.common.audit.AuditableEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "job_execution")
public class JobExecution extends AuditableEntity {

	@Column(name = "job_name", nullable = false, length = 100)
	private String jobName;

	@Column(name = "started_at", nullable = false)
	private Instant startedAt;

	@Column(name = "finished_at")
	private Instant finishedAt;

	@Column(name = "status", nullable = false, length = 50)
	private String status;

	@Column(name = "message", length = 500)
	private String message;

	@Column(name = "records_processed")
	private Integer recordsProcessed;

	public JobExecution() {}

	public JobExecution(String jobName) {
		this.jobName = jobName;
		this.startedAt = Instant.now();
		this.status = "RUNNING";
	}

	public String getJobName() { return jobName; }
	public void setJobName(String jobName) { this.jobName = jobName; }

	public Instant getStartedAt() { return startedAt; }
	public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }

	public Instant getFinishedAt() { return finishedAt; }
	public void setFinishedAt(Instant finishedAt) { this.finishedAt = finishedAt; }

	public String getStatus() { return status; }
	public void setStatus(String status) { this.status = status; }

	public String getMessage() { return message; }
	public void setMessage(String message) { this.message = message; }

	public Integer getRecordsProcessed() { return recordsProcessed; }
	public void setRecordsProcessed(Integer recordsProcessed) { this.recordsProcessed = recordsProcessed; }
}
