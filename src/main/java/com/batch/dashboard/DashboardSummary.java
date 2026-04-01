package com.batch.dashboard;

import com.batch.execution.ExecutionSummaryView;
import java.util.List;

public record DashboardSummary(
        int totalJobCount,
        int runningJobCount,
        int failedJobCount,
        List<DashboardJobCard> jobCards,
        List<ExecutionSummaryView> recentExecutions
) {
}
