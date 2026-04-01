package com.batch.dashboard;

public record ChartSummaryView(
        long totalExecutions,
        long totalFailures,
        double failureRate
) {
}
