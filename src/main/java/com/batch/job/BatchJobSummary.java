package com.batch.job;

import com.batch.schedule.BatchSchedule;
import java.time.LocalDateTime;
import java.util.List;

public record BatchJobSummary(
        String jobName,
        String displayName,
        String description,
        String jobGroup,
        boolean active,
        boolean restartable,
        boolean allowParallel,
        String latestStatus,
        LocalDateTime latestExecutionTime,
        boolean running,
        BatchSchedule schedule,
        List<JobParameterDefinition> parameters
) {
}
