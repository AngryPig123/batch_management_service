package com.batch.dashboard;

import java.time.LocalDateTime;

public record DashboardJobCard(
        String jobName,
        String displayName,
        long executionCount,
        String latestStatus,
        LocalDateTime latestExecutionTime,
        boolean running
) {
}
