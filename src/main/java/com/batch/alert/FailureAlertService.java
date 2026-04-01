package com.batch.alert;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.JobExecution;
import org.springframework.stereotype.Service;

@Service
public class FailureAlertService {

    private static final Logger log = LoggerFactory.getLogger(FailureAlertService.class);

    private final JobAlertPolicyRepository repository;

    public FailureAlertService(JobAlertPolicyRepository repository) {
        this.repository = repository;
    }

    public void notifyFailure(JobExecution execution) {
        repository.findByJobName(execution.getJobInstance().getJobName())
                .filter(JobAlertPolicy::isNotifyOnFailure)
                .ifPresent(policy -> log.error(
                        "BATCH FAILURE ALERT job={} executionId={} slack={} emails={} message={}",
                        execution.getJobInstance().getJobName(),
                        execution.getId(),
                        policy.getSlackChannel(),
                        policy.getEmailRecipients(),
                        execution.getExitStatus().getExitDescription()
                ));
    }
}
