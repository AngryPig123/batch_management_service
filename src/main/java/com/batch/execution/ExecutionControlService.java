package com.batch.execution;

import com.batch.job.BatchJobDefinition;
import com.batch.job.JobMetadataRegistry;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameter;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.repository.JobRestartException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class ExecutionControlService {

    private final JobOperator jobOperator;
    private final JobLauncher jobLauncher;
    private final Map<String, Job> jobs;
    private final JobMetadataRegistry jobMetadataRegistry;
    private final JobParameterMapper jobParameterMapper;
    private final JobExplorer jobExplorer;
    private final ExecutionRequestAuditRepository auditRepository;
    private final ExecutionControlRecordRepository controlRepository;
    private final ObjectMapper objectMapper;

    public ExecutionControlService(JobOperator jobOperator,
                                   JobLauncher jobLauncher,
                                   Map<String, Job> jobs,
                                   JobMetadataRegistry jobMetadataRegistry,
                                   JobParameterMapper jobParameterMapper,
                                   JobExplorer jobExplorer,
                                   ExecutionRequestAuditRepository auditRepository,
                                   ExecutionControlRecordRepository controlRepository,
                                   ObjectMapper objectMapper) {
        this.jobOperator = jobOperator;
        this.jobLauncher = jobLauncher;
        this.jobs = jobs;
        this.jobMetadataRegistry = jobMetadataRegistry;
        this.jobParameterMapper = jobParameterMapper;
        this.jobExplorer = jobExplorer;
        this.auditRepository = auditRepository;
        this.controlRepository = controlRepository;
        this.objectMapper = objectMapper;
    }

    @PreAuthorize("hasRole('ADMIN')")
    public boolean stop(Long executionId) {
        try {
            boolean stopped = jobOperator.stop(executionId);
            upsertStopRequest(executionId);
            return stopped;
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to stop execution " + executionId, ex);
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    public Long restart(Long executionId) {
        try {
            Long restartedId = jobOperator.restart(executionId);
            JobExecution restartedExecution = jobExplorer.getJobExecution(restartedId);
            Map<String, String> rawParameters = toRawMap(restartedExecution.getJobParameters());
            saveAudit(restartedExecution.getJobInstance().getJobName(), restartedId, "RESTART", rawParameters);
            return restartedId;
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to restart execution " + executionId, ex);
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    public Long rerun(String jobName) {
        try {
            Job job = getJob(jobName);
            JobExecution latestExecution = latestExecution(jobName);
            JobParametersBuilder builder = latestExecution != null
                    ? new JobParametersBuilder(latestExecution.getJobParameters())
                    : new JobParametersBuilder();
            builder.addLong("requestedAt", System.currentTimeMillis(), true);
            JobExecution newExecution = jobLauncher.run(job, builder.toJobParameters());
            saveAudit(jobName, newExecution.getId(), "RERUN", toRawMap(newExecution.getJobParameters()));
            return newExecution.getId();
        } catch (JobExecutionAlreadyRunningException
                 | JobRestartException
                 | JobInstanceAlreadyCompleteException ex) {
            throw new IllegalStateException("Failed to rerun job " + jobName, ex);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to launch job " + jobName, ex);
        }
    }

    @PreAuthorize("hasAnyRole('ADMIN','DEVELOPER')")
    public Long launch(String jobName, Map<String, String> rawParameters) {
        try {
            Job job = getJob(jobName);
            BatchJobDefinition definition = jobMetadataRegistry.getDefinition(jobName);
            JobParameters parameters = jobParameterMapper.toJobParameters(definition, rawParameters);
            JobExecution execution = jobLauncher.run(job, parameters);
            saveAudit(jobName, execution.getId(), "RUN", rawParameters);
            return execution.getId();
        } catch (JobLaunchValidationException ex) {
            throw ex;
        } catch (JobExecutionAlreadyRunningException
                 | JobRestartException
                 | JobInstanceAlreadyCompleteException ex) {
            throw new IllegalStateException("Failed to run job " + jobName, ex);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to launch job " + jobName, ex);
        }
    }

    public ExecutionStatusView getExecutionStatus(Long executionId) {
        JobExecution execution = jobExplorer.getJobExecution(executionId);
        if (execution == null) {
            throw new IllegalArgumentException("Unknown execution: " + executionId);
        }
        ExecutionControlRecord control = controlRepository.findById(executionId).orElse(null);
        markStopCompletedIfNeeded(execution, control);
        return new ExecutionStatusView(
                executionId,
                execution.getJobInstance().getJobName(),
                execution.getStatus().name(),
                execution.isRunning(),
                control != null && control.isStopRequested(),
                control != null ? control.getStopRequestedBy() : null,
                control != null ? control.getStopRequestedAt() : null,
                execution.getEndTime(),
                execution.getExitStatus().getExitCode(),
                toProgress(execution)
        );
    }

    public ExecutionRequestAuditView getRequestAudit(Long executionId) {
        return auditRepository.findByJobExecutionId(executionId)
                .map(audit -> new ExecutionRequestAuditView(
                        audit.getRequestType(),
                        audit.getRequestedBy(),
                        audit.getRequestedAt(),
                        readParametersJson(audit.getParametersJson())
                ))
                .orElse(null);
    }

    public ExecutionControlRecord getControlRecord(Long executionId) {
        return controlRepository.findById(executionId).orElse(null);
    }

    private void upsertStopRequest(Long executionId) {
        ExecutionControlRecord record = controlRepository.findById(executionId).orElseGet(ExecutionControlRecord::new);
        record.setJobExecutionId(executionId);
        record.setStopRequested(true);
        record.setStopRequestedBy(currentUsername());
        record.setStopRequestedAt(LocalDateTime.now());
        controlRepository.save(record);
    }

    private void markStopCompletedIfNeeded(JobExecution execution, ExecutionControlRecord control) {
        if (control == null || control.getStopCompletedAt() != null || execution.isRunning()) {
            return;
        }
        if ("STOPPED".equals(execution.getStatus().name()) || "FAILED".equals(execution.getStatus().name()) || "COMPLETED".equals(execution.getStatus().name())) {
            control.setStopCompletedAt(LocalDateTime.now());
            controlRepository.save(control);
        }
    }

    private void saveAudit(String jobName, Long executionId, String requestType, Map<String, String> rawParameters) {
        ExecutionRequestAudit audit = new ExecutionRequestAudit();
        audit.setJobName(jobName);
        audit.setJobExecutionId(executionId);
        audit.setRequestType(requestType);
        audit.setRequestedBy(currentUsername());
        audit.setParametersJson(writeParametersJson(rawParameters));
        auditRepository.save(audit);
    }

    private String currentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null ? authentication.getName() : "system";
    }

    private Job getJob(String jobName) {
        Job job = jobs.get(jobName);
        if (job == null) {
            throw new IllegalArgumentException("Unknown job: " + jobName);
        }
        return job;
    }

    private JobExecution latestExecution(String jobName) {
        return jobExplorer.getJobInstances(jobName, 0, 1).stream()
                .findFirst()
                .flatMap(instance -> jobExplorer.getJobExecutions(instance).stream()
                        .max(Comparator.comparing(JobExecution::getCreateTime)))
                .orElse(null);
    }

    private Map<String, String> toRawMap(JobParameters parameters) {
        Map<String, String> map = new LinkedHashMap<>();
        for (Map.Entry<String, JobParameter<?>> entry : parameters.getParameters().entrySet()) {
            if ("requestedAt".equals(entry.getKey())) {
                continue;
            }
            map.put(entry.getKey(), String.valueOf(entry.getValue().getValue()));
        }
        return map;
    }

    private String writeParametersJson(Map<String, String> rawParameters) {
        try {
            return objectMapper.writeValueAsString(rawParameters);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Failed to serialize parameters", ex);
        }
    }

    private Map<String, String> readParametersJson(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, String>>() {});
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Failed to deserialize parameters", ex);
        }
    }

    private ExecutionProgressView toProgress(JobExecution execution) {
        int total = execution.getStepExecutions().size();
        int completed = (int) execution.getStepExecutions().stream()
                .filter(step -> "COMPLETED".equals(step.getStatus().name()))
                .count();
        String currentStep = execution.getStepExecutions().stream()
                .filter(step -> "STARTED".equals(step.getStatus().name()) || "STARTING".equals(step.getStatus().name()))
                .map(step -> step.getStepName())
                .findFirst()
                .orElse(total > completed ? "처리 중" : "완료");
        int percent = total == 0 ? 0 : Math.min(100, (completed * 100) / total);
        return new ExecutionProgressView(total, completed, percent, currentStep);
    }
}
