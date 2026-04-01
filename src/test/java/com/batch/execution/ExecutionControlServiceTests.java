package com.batch.execution;

import com.batch.job.BatchJobDefinition;
import com.batch.job.JobMetadataRegistry;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.JobOperator;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ExecutionControlServiceTests {

    @Test
    void rethrowsValidationExceptionWithoutWrapping() {
        JobOperator jobOperator = mock(JobOperator.class);
        JobLauncher jobLauncher = mock(JobLauncher.class);
        JobMetadataRegistry jobMetadataRegistry = mock(JobMetadataRegistry.class);
        JobParameterMapper jobParameterMapper = mock(JobParameterMapper.class);
        JobExplorer jobExplorer = mock(JobExplorer.class);
        ExecutionRequestAuditRepository auditRepository = mock(ExecutionRequestAuditRepository.class);
        ExecutionControlRecordRepository controlRepository = mock(ExecutionControlRecordRepository.class);
        org.springframework.batch.core.Job job = mock(org.springframework.batch.core.Job.class);

        ExecutionControlService service = new ExecutionControlService(
                jobOperator,
                jobLauncher,
                Map.of("sampleJob", job),
                jobMetadataRegistry,
                jobParameterMapper,
                jobExplorer,
                auditRepository,
                controlRepository,
                new ObjectMapper()
        );

        BatchJobDefinition definition = mock(BatchJobDefinition.class);
        Map<String, String> rawParameters = new LinkedHashMap<>();
        JobLaunchValidationException validationException =
                new JobLaunchValidationException(Map.of("targetDate", "required"));

        when(jobMetadataRegistry.getDefinition("sampleJob")).thenReturn(definition);
        when(jobParameterMapper.toJobParameters(definition, rawParameters)).thenThrow(validationException);

        JobLaunchValidationException thrown = assertThrows(
                JobLaunchValidationException.class,
                () -> service.launch("sampleJob", rawParameters)
        );

        assertSame(validationException, thrown);
    }
}
