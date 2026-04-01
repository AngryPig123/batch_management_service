package com.batch.schedule;

public enum ScheduleOption {
    EVERY_5_MINUTES("5분마다 실행"),
    DAILY("매일 지정 시간 실행"),
    WEEKLY("매주 지정 요일 실행");

    private final String label;

    ScheduleOption(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
