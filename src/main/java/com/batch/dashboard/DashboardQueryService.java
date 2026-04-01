package com.batch.dashboard;

import com.batch.execution.ExecutionQueryService;
import com.batch.execution.ExecutionSummaryView;
import com.batch.job.JobCatalogService;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class DashboardQueryService {

    private final JobCatalogService jobCatalogService;
    private final ExecutionQueryService executionQueryService;

    public DashboardQueryService(JobCatalogService jobCatalogService,
                                 ExecutionQueryService executionQueryService) {
        this.jobCatalogService = jobCatalogService;
        this.executionQueryService = executionQueryService;
    }

    public DashboardSummary getSummary() {
        return getSummary(jobCatalogService.getJobSummaries());
    }

    public DashboardSummary getSummary(List<com.batch.job.BatchJobSummary> jobSummaries) {
        List<DashboardJobCard> cards = jobSummaries.stream()
                .map(job -> new DashboardJobCard(
                        job.jobName(),
                        job.displayName(),
                        executionQueryService.countExecutions(job.jobName()),
                        job.latestStatus(),
                        job.latestExecutionTime(),
                        job.running()
                ))
                .toList();

        List<ExecutionSummaryView> recentExecutions = jobSummaries.stream()
                .flatMap(job -> executionQueryService.findExecutions(job.jobName(), 5).stream())
                .sorted(Comparator.comparing(ExecutionSummaryView::startTime, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(10)
                .toList();

        int runningCount = (int) cards.stream().filter(DashboardJobCard::running).count();
        int failedCount = (int) cards.stream().filter(card -> "FAILED".equals(card.latestStatus())).count();

        return new DashboardSummary(
                cards.size(),
                runningCount,
                failedCount,
                cards,
                recentExecutions
        );
    }
}
