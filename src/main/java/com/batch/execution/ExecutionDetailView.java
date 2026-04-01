package com.batch.execution;

import java.time.LocalDateTime;
import java.util.List;

public record ExecutionDetailView(
        Long executionId,
        String jobName,
        String status,
        boolean running,
        boolean stopRequested,
        String stopRequestedBy,
        LocalDateTime stopRequestedAt,
        LocalDateTime stopCompletedAt,
        LocalDateTime startTime,
        LocalDateTime endTime,
        String exitCode,
        String exitDescription,
        String failureMessage,
        List<ExecutionParameterView> parameters,
        List<StepExecutionView> steps,
        ExecutionRequestAuditView requestAudit
) {
}
