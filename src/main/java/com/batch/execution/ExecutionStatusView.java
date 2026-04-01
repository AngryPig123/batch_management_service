package com.batch.execution;

import java.time.LocalDateTime;

public record ExecutionStatusView(
        Long executionId,
        String jobName,
        String status,
        boolean running,
        boolean stopRequested,
        String stopRequestedBy,
        LocalDateTime stopRequestedAt,
        LocalDateTime endTime,
        String exitCode,
        ExecutionProgressView progress
) {
}
