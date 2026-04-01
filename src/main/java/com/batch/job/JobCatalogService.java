package com.batch.job;

import com.batch.execution.ExecutionQueryService;
import com.batch.schedule.BatchScheduleRepository;
import java.util.List;
import org.springframework.util.StringUtils;
import org.springframework.stereotype.Service;

@Service
public class JobCatalogService {

    private final ExecutionQueryService executionQueryService;
    private final BatchScheduleRepository scheduleRepository;
    private final JobMetadataRegistry jobMetadataRegistry;

    public JobCatalogService(ExecutionQueryService executionQueryService,
                             BatchScheduleRepository scheduleRepository,
                             JobMetadataRegistry jobMetadataRegistry) {
        this.executionQueryService = executionQueryService;
        this.scheduleRepository = scheduleRepository;
        this.jobMetadataRegistry = jobMetadataRegistry;
    }

    public List<BatchJobSummary> getJobSummaries() {
        return getJobSummaries(null, null, null);
    }

    public List<BatchJobSummary> getJobSummaries(String keyword, String status, String jobGroup) {
        return jobMetadataRegistry.getDefinitions().stream()
                .map(this::toSummary)
                .filter(summary -> matches(summary, keyword, status, jobGroup))
                .toList();
    }

    public BatchJobDefinition getJob(String jobName) {
        return jobMetadataRegistry.getDefinition(jobName);
    }

    private BatchJobSummary toSummary(BatchJobDefinition definition) {
        var latestExecution = executionQueryService.findLatestExecution(definition.jobName());
        var schedule = scheduleRepository.findFirstByJobNameAndActiveTrueOrderByUpdatedAtDesc(definition.jobName()).orElse(null);
        return new BatchJobSummary(
                definition.jobName(),
                definition.displayName(),
                definition.description(),
                definition.jobGroup(),
                definition.active(),
                definition.restartable(),
                definition.allowParallel(),
                latestExecution != null ? latestExecution.status() : "NOT_RUN",
                latestExecution != null ? latestExecution.startTime() : null,
                executionQueryService.isRunning(definition.jobName()),
                schedule,
                definition.parameters()
        );
    }

    private boolean matches(BatchJobSummary summary, String keyword, String status, String jobGroup) {
        boolean keywordMatch = !StringUtils.hasText(keyword)
                || summary.jobName().toLowerCase().contains(keyword.toLowerCase())
                || summary.displayName().toLowerCase().contains(keyword.toLowerCase());
        boolean statusMatch = !StringUtils.hasText(status) || status.equalsIgnoreCase(summary.latestStatus());
        boolean groupMatch = !StringUtils.hasText(jobGroup) || jobGroup.equalsIgnoreCase(summary.jobGroup());
        return keywordMatch && statusMatch && groupMatch;
    }
}
