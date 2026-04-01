package com.batch.job;

public record JobParameterDefinition(
        String key,
        JobParameterType type,
        boolean required,
        String description,
        boolean identifying,
        String defaultValue
) {
}
