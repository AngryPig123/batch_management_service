package com.batch.execution;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.stereotype.Service;

@Service
public class ExecutionQueryService {

    private final JobExplorer jobExplorer;
    private final ExecutionRequestAuditRepository auditRepository;
    private final ExecutionControlRecordRepository controlRepository;

    public ExecutionQueryService(JobExplorer jobExplorer,
                                 ExecutionRequestAuditRepository auditRepository,
                                 ExecutionControlRecordRepository controlRepository) {
        this.jobExplorer = jobExplorer;
        this.auditRepository = auditRepository;
        this.controlRepository = controlRepository;
    }

    public List<ExecutionSummaryView> findExecutions(String jobName, int count) {
        return jobExplorer.getJobInstances(jobName, 0, count).stream()
                .flatMap(instance -> jobExplorer.getJobExecutions(instance).stream())
                .sorted(Comparator.comparing(JobExecution::getCreateTime, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(count)
                .map(this::toSummary)
                .toList();
    }

    public ExecutionSummaryView findLatestExecution(String jobName) {
        return findExecutions(jobName, 1).stream().findFirst().orElse(null);
    }

    public long countExecutions(String jobName) {
        return jobExplorer.getJobInstances(jobName, 0, Integer.MAX_VALUE).stream()
                .mapToLong(instance -> jobExplorer.getJobExecutions(instance).size())
                .sum();
    }

    public boolean isRunning(String jobName) {
        return !jobExplorer.findRunningJobExecutions(jobName).isEmpty();
    }

    public JobLaunchForm buildLaunchFormFromLatestExecution(String jobName) {
        JobLaunchForm form = new JobLaunchForm();
        ExecutionSummaryView latest = findLatestExecution(jobName);
        if (latest == null) {
            return form;
        }
        JobExecution execution = jobExplorer.getJobExecution(latest.executionId());
        if (execution == null) {
            return form;
        }
        execution.getJobParameters().getParameters().forEach((key, value) -> {
            if (!"requestedAt".equals(key)) {
                form.getParams().put(key, Objects.toString(value.getValue(), ""));
            }
        });
        return form;
    }

    public ExecutionDetailView getExecution(Long executionId) {
        JobExecution jobExecution = jobExplorer.getJobExecution(executionId);
        if (jobExecution == null) {
            throw new IllegalArgumentException("Unknown execution: " + executionId);
        }

        List<ExecutionParameterView> parameters = jobExecution.getJobParameters().getParameters().entrySet().stream()
                .map(entry -> new ExecutionParameterView(entry.getKey(), Objects.toString(entry.getValue().getValue(), "")))
                .toList();

        List<StepExecutionView> steps = jobExecution.getStepExecutions().stream()
                .sorted(Comparator.comparing(StepExecution::getStartTime, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(this::toStepView)
                .toList();
        ExecutionControlRecord control = controlRepository.findById(executionId).orElse(null);
        ExecutionRequestAuditView audit = auditRepository.findByJobExecutionId(executionId)
                .map(entity -> new ExecutionRequestAuditView(
                        entity.getRequestType(),
                        entity.getRequestedBy(),
                        entity.getRequestedAt(),
                        readAuditParameters(entity.getParametersJson())
                ))
                .orElse(null);
        String failureMessage = resolveFailureMessage(jobExecution, steps);

        return new ExecutionDetailView(
                executionId,
                jobExecution.getJobInstance().getJobName(),
                jobExecution.getStatus().name(),
                jobExecution.isRunning(),
                control != null && control.isStopRequested(),
                control != null ? control.getStopRequestedBy() : null,
                control != null ? control.getStopRequestedAt() : null,
                control != null ? control.getStopCompletedAt() : null,
                jobExecution.getStartTime(),
                jobExecution.getEndTime(),
                jobExecution.getExitStatus().getExitCode(),
                jobExecution.getExitStatus().getExitDescription(),
                failureMessage,
                parameters,
                steps,
                audit
        );
    }

    private ExecutionSummaryView toSummary(JobExecution execution) {
        return new ExecutionSummaryView(
                execution.getId(),
                execution.getJobInstance().getJobName(),
                execution.getStatus().name(),
                execution.getStartTime(),
                execution.getEndTime(),
                execution.getExitStatus().getExitCode()
        );
    }

    private StepExecutionView toStepView(StepExecution stepExecution) {
        return new StepExecutionView(
                stepExecution.getStepName(),
                stepExecution.getStatus().name(),
                stepExecution.getReadCount(),
                stepExecution.getWriteCount(),
                stepExecution.getCommitCount(),
                stepExecution.getRollbackCount(),
                stepExecution.getSkipCount(),
                stepExecution.getExitStatus().getExitDescription()
        );
    }

    private String resolveFailureMessage(JobExecution execution, List<StepExecutionView> steps) {
        if ("FAILED".equals(execution.getStatus().name()) && execution.getExitStatus().getExitDescription() != null
                && !execution.getExitStatus().getExitDescription().isBlank()) {
            return execution.getExitStatus().getExitDescription();
        }
        return steps.stream()
                .map(StepExecutionView::exitDescription)
                .filter(Objects::nonNull)
                .filter(description -> !description.isBlank())
                .findFirst()
                .orElse("");
    }

    private java.util.Map<String, String> readAuditParameters(String json) {
        try {
            return new com.fasterxml.jackson.databind.ObjectMapper().readValue(
                    json,
                    new com.fasterxml.jackson.core.type.TypeReference<java.util.Map<String, String>>() {}
            );
        } catch (com.fasterxml.jackson.core.JsonProcessingException ex) {
            throw new IllegalStateException("Failed to read audit parameters", ex);
        }
    }
}
