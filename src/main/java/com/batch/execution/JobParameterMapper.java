package com.batch.execution;

import com.batch.job.BatchJobDefinition;
import com.batch.job.JobParameterDefinition;
import com.batch.job.JobParameterType;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class JobParameterMapper {

    public JobParameters toJobParameters(BatchJobDefinition definition, Map<String, String> rawValues) {
        JobParametersBuilder builder = new JobParametersBuilder();
        Map<String, String> fieldErrors = new LinkedHashMap<>();

        for (JobParameterDefinition parameter : definition.parameters()) {
            String rawValue = rawValues.get(parameter.key());
            if (!StringUtils.hasText(rawValue)) {
                if (parameter.type() == JobParameterType.BOOLEAN && rawValue != null) {
                    rawValue = rawValue.trim();
                } else if (parameter.required()) {
                    fieldErrors.put(parameter.key(), "필수 값입니다.");
                    continue;
                } else {
                    continue;
                }
            }

            try {
                addValue(builder, parameter, rawValue);
            } catch (IllegalArgumentException ex) {
                fieldErrors.put(parameter.key(), ex.getMessage());
            }
        }

        if (!fieldErrors.isEmpty()) {
            throw new JobLaunchValidationException(fieldErrors);
        }

        builder.addLong("requestedAt", System.currentTimeMillis(), true);
        return builder.toJobParameters();
    }

    private void addValue(JobParametersBuilder builder, JobParameterDefinition parameter, String rawValue) {
        switch (parameter.type()) {
            case STRING -> builder.addString(parameter.key(), rawValue, parameter.identifying());
            case LONG -> builder.addLong(parameter.key(), parseLong(rawValue), parameter.identifying());
            case DOUBLE -> builder.addDouble(parameter.key(), parseDouble(rawValue), parameter.identifying());
            case DATE -> builder.addLocalDate(parameter.key(), parseDate(rawValue), parameter.identifying());
            case BOOLEAN -> builder.addJobParameter(parameter.key(), parseBoolean(rawValue), Boolean.class, parameter.identifying());
        }
    }

    private Long parseLong(String rawValue) {
        try {
            return Long.parseLong(rawValue);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("숫자(Long) 형식이 아닙니다.");
        }
    }

    private Double parseDouble(String rawValue) {
        try {
            return Double.parseDouble(rawValue);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("숫자(Double) 형식이 아닙니다.");
        }
    }

    private LocalDate parseDate(String rawValue) {
        try {
            return LocalDate.parse(rawValue);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("날짜 형식은 yyyy-MM-dd 이어야 합니다.");
        }
    }

    private Boolean parseBoolean(String rawValue) {
        if ("true".equalsIgnoreCase(rawValue) || "false".equalsIgnoreCase(rawValue)) {
            return Boolean.parseBoolean(rawValue);
        }
        throw new IllegalArgumentException("Boolean 형식이 아닙니다.");
    }
}
