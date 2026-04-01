package com.batch.execution;

import java.util.Map;

public class JobLaunchValidationException extends RuntimeException {

    private final Map<String, String> fieldErrors;

    public JobLaunchValidationException(Map<String, String> fieldErrors) {
        super("Invalid job parameters");
        this.fieldErrors = fieldErrors;
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}
