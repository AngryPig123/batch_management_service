package com.batch.execution;

import com.batch.job.BatchJobDefinition;
import com.batch.job.JobParameterDefinition;
import com.batch.job.JobParameterType;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.JobParameters;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JobParameterMapperTests {

    private final JobParameterMapper mapper = new JobParameterMapper();

    @Test
    void convertsDeclaredParameters() {
        BatchJobDefinition definition = new BatchJobDefinition(
                "sampleJob",
                "sample",
                "desc",
                "DEFAULT",
                true,
                true,
                false,
                List.of(
                        new JobParameterDefinition("requestName", JobParameterType.STRING, true, "", true, ""),
                        new JobParameterDefinition("targetDate", JobParameterType.DATE, true, "", true, ""),
                        new JobParameterDefinition("dryRun", JobParameterType.BOOLEAN, false, "", false, "")
                )
        );

        JobParameters parameters = mapper.toJobParameters(definition, Map.of(
                "requestName", "ops",
                "targetDate", "2026-04-01",
                "dryRun", "true"
        ));

        assertEquals("ops", parameters.getString("requestName"));
        assertEquals(LocalDate.parse("2026-04-01"), parameters.getLocalDate("targetDate"));
        assertEquals(Boolean.TRUE, parameters.getParameters().get("dryRun").getValue());
        assertNotNull(parameters.getLong("requestedAt"));
    }

    @Test
    void rejectsMissingRequiredValues() {
        BatchJobDefinition definition = new BatchJobDefinition(
                "sampleJob",
                "sample",
                "desc",
                "DEFAULT",
                true,
                true,
                false,
                List.of(new JobParameterDefinition("targetDate", JobParameterType.DATE, true, "", true, ""))
        );

        JobLaunchValidationException exception = assertThrows(
                JobLaunchValidationException.class,
                () -> mapper.toJobParameters(definition, Map.of())
        );

        assertEquals("필수 값입니다.", exception.getFieldErrors().get("targetDate"));
    }
}
