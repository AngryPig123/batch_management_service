package com.batch.alert;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.stereotype.Component;

@Component
public class BatchFailureAlertListener implements JobExecutionListener {

    private final FailureAlertService failureAlertService;

    public BatchFailureAlertListener(FailureAlertService failureAlertService) {
        this.failureAlertService = failureAlertService;
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        if (jobExecution.getStatus() == BatchStatus.FAILED) {
            failureAlertService.notifyFailure(jobExecution);
        }
    }
}
