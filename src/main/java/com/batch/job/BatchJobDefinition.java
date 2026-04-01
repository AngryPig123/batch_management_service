package com.batch.job;

public record BatchJobDefinition(
        String jobName,
        String displayName,
        String description,
        String jobGroup,
        boolean active,
        boolean restartable,
        boolean allowParallel,
        java.util.List<JobParameterDefinition> parameters
) {
}
