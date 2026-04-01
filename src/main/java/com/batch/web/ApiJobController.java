package com.batch.web;

import com.batch.execution.ExecutionControlService;
import com.batch.execution.ExecutionDetailView;
import com.batch.execution.ExecutionQueryService;
import com.batch.execution.JobLaunchRequest;
import com.batch.execution.JobLaunchValidationException;
import com.batch.execution.ExecutionStatusView;
import com.batch.job.BatchJobSummary;
import com.batch.job.JobCatalogService;
import com.batch.schedule.BatchSchedule;
import com.batch.schedule.BatchScheduleForm;
import com.batch.schedule.ScheduleService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ExceptionHandler;

@RestController
@RequestMapping("/api")
public class ApiJobController {

    private final JobCatalogService jobCatalogService;
    private final ExecutionQueryService executionQueryService;
    private final ScheduleService scheduleService;
    private final ExecutionControlService executionControlService;

    public ApiJobController(JobCatalogService jobCatalogService,
                            ExecutionQueryService executionQueryService,
                            ScheduleService scheduleService,
                            ExecutionControlService executionControlService) {
        this.jobCatalogService = jobCatalogService;
        this.executionQueryService = executionQueryService;
        this.scheduleService = scheduleService;
        this.executionControlService = executionControlService;
    }

    @GetMapping("/jobs")
    public List<BatchJobSummary> jobs() {
        return jobCatalogService.getJobSummaries();
    }

    @GetMapping("/jobs/{jobName}/executions")
    public List<?> executions(@PathVariable String jobName) {
        return executionQueryService.findExecutions(jobName, 20);
    }

    @PostMapping("/jobs/{jobName}/executions")
    @ResponseStatus(HttpStatus.CREATED)
    public Long launch(@PathVariable String jobName,
                       @RequestBody JobLaunchRequest request) {
        return executionControlService.launch(jobName, request.getParams());
    }

    @GetMapping("/executions/{executionId}")
    public ExecutionDetailView execution(@PathVariable Long executionId) {
        return executionQueryService.getExecution(executionId);
    }

    @GetMapping("/executions/{executionId}/status")
    public ExecutionStatusView executionStatus(@PathVariable Long executionId) {
        return executionControlService.getExecutionStatus(executionId);
    }

    @PostMapping("/jobs/{jobName}/schedules")
    @ResponseStatus(HttpStatus.CREATED)
    public BatchSchedule createSchedule(@PathVariable String jobName,
                                        @Valid @RequestBody BatchScheduleForm form) {
        return scheduleService.save(jobName, form, "api");
    }

    @PutMapping("/jobs/{jobName}/schedules")
    public BatchSchedule updateSchedule(@PathVariable String jobName,
                                        @Valid @RequestBody BatchScheduleForm form) {
        return scheduleService.save(jobName, form, "api");
    }

    @PostMapping("/executions/{executionId}/stop")
    public boolean stop(@PathVariable Long executionId) {
        return executionControlService.stop(executionId);
    }

    @PostMapping("/jobs/{jobName}/rerun")
    public Long rerun(@PathVariable String jobName) {
        return executionControlService.rerun(jobName);
    }

    @PostMapping("/executions/{executionId}/restart")
    public Long restart(@PathVariable Long executionId) {
        return executionControlService.restart(executionId);
    }

    @ExceptionHandler(JobLaunchValidationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public java.util.Map<String, String> handleValidation(JobLaunchValidationException ex) {
        return ex.getFieldErrors();
    }
}
