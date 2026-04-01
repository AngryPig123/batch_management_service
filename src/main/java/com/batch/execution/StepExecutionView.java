package com.batch.execution;

public record StepExecutionView(
        String stepName,
        String status,
        long readCount,
        long writeCount,
        long commitCount,
        long rollbackCount,
        long skipCount,
        String exitDescription
) {
}
