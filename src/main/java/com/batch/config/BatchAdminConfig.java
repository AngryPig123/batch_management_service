package com.batch.config;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.JobParametersIncrementer;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class BatchAdminConfig {

    @Bean
    public JobParametersIncrementer defaultIncrementer() {
        return parameters -> new org.springframework.batch.core.JobParametersBuilder(parameters)
                .addLong("requestedAt", System.currentTimeMillis())
                .toJobParameters();
    }

    @Bean
    public Job sampleJob(JobRepository jobRepository,
                         JobParametersIncrementer defaultIncrementer,
                         Step preValidationStep,
                         Step mainProcessingStep,
                         Step postProcessingStep) {
        return new JobBuilder("sampleJob", jobRepository)
                .incrementer(defaultIncrementer)
                .start(preValidationStep)
                .next(mainProcessingStep)
                .next(postProcessingStep)
                .build();
    }

    @Bean
    public Job dailySettlementJob(JobRepository jobRepository,
                                  JobParametersIncrementer defaultIncrementer,
                                  Step settlementValidationStep,
                                  Step settlementProcessingStep,
                                  Step settlementSummaryStep) {
        return new JobBuilder("dailySettlementJob", jobRepository)
                .incrementer(defaultIncrementer)
                .start(settlementValidationStep)
                .next(settlementProcessingStep)
                .next(settlementSummaryStep)
                .build();
    }

    @Bean
    public Step preValidationStep(JobRepository jobRepository,
                                  PlatformTransactionManager transactionManager) {
        return new StepBuilder("preValidationStep", jobRepository)
                .tasklet((contribution, chunkContext) -> RepeatStatus.FINISHED, transactionManager)
                .build();
    }

    @Bean
    public Step mainProcessingStep(JobRepository jobRepository,
                                   PlatformTransactionManager transactionManager) {
        return new StepBuilder("mainProcessingStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    Thread.sleep(500L);
                    contribution.getStepExecution().getExecutionContext().put("processedCount", 100);
                    return RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }

    @Bean
    public Step postProcessingStep(JobRepository jobRepository,
                                   PlatformTransactionManager transactionManager) {
        return new StepBuilder("postProcessingStep", jobRepository)
                .tasklet((contribution, chunkContext) -> RepeatStatus.FINISHED, transactionManager)
                .build();
    }

    @Bean
    public Step settlementValidationStep(JobRepository jobRepository,
                                         PlatformTransactionManager transactionManager) {
        return new StepBuilder("settlementValidationStep", jobRepository)
                .tasklet((contribution, chunkContext) -> RepeatStatus.FINISHED, transactionManager)
                .build();
    }

    @Bean
    public Step settlementProcessingStep(JobRepository jobRepository,
                                         PlatformTransactionManager transactionManager) {
        return new StepBuilder("settlementProcessingStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    Thread.sleep(300L);
                    return RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }

    @Bean
    public Step settlementSummaryStep(JobRepository jobRepository,
                                      PlatformTransactionManager transactionManager) {
        return new StepBuilder("settlementSummaryStep", jobRepository)
                .tasklet((contribution, chunkContext) -> RepeatStatus.FINISHED, transactionManager)
                .build();
    }
}
