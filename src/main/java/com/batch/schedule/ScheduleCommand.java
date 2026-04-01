package com.batch.schedule;

public record ScheduleCommand(
        String cronExpression,
        String timezone,
        boolean active,
        String description
) {
}
