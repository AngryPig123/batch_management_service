package com.batch.execution;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "batch_execution_control")
public class ExecutionControlRecord {

    @Id
    private Long jobExecutionId;

    @Column(nullable = false)
    private boolean stopRequested;

    @Column(length = 100)
    private String stopRequestedBy;

    private LocalDateTime stopRequestedAt;

    private LocalDateTime stopCompletedAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    void onWrite() {
        updatedAt = LocalDateTime.now();
    }

    public Long getJobExecutionId() { return jobExecutionId; }
    public void setJobExecutionId(Long jobExecutionId) { this.jobExecutionId = jobExecutionId; }
    public boolean isStopRequested() { return stopRequested; }
    public void setStopRequested(boolean stopRequested) { this.stopRequested = stopRequested; }
    public String getStopRequestedBy() { return stopRequestedBy; }
    public void setStopRequestedBy(String stopRequestedBy) { this.stopRequestedBy = stopRequestedBy; }
    public LocalDateTime getStopRequestedAt() { return stopRequestedAt; }
    public void setStopRequestedAt(LocalDateTime stopRequestedAt) { this.stopRequestedAt = stopRequestedAt; }
    public LocalDateTime getStopCompletedAt() { return stopCompletedAt; }
    public void setStopCompletedAt(LocalDateTime stopCompletedAt) { this.stopCompletedAt = stopCompletedAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
