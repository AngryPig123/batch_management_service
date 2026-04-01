package com.batch.schedule;

public record SchedulePresentation(
        String label,
        String cronExpression
) {
}
