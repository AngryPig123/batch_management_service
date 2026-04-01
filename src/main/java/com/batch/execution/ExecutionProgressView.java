package com.batch.execution;

public record ExecutionProgressView(
        int totalSteps,
        int completedSteps,
        int progressPercent,
        String currentStep
) {
}
