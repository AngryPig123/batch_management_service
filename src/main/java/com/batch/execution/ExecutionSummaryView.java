package com.batch.execution;

import java.time.LocalDateTime;

public record ExecutionSummaryView(
        Long executionId,
        String jobName,
        String status,
        LocalDateTime startTime,
        LocalDateTime endTime,
        String exitCode
) {
}
