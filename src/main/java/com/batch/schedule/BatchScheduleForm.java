package com.batch.schedule;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class BatchScheduleForm {

    @NotNull
    private ScheduleOption scheduleOption;

    @NotBlank
    @Size(max = 100)
    private String timezone;

    @NotBlank
    @Size(max = 100)
    private String scheduleName;

    @Min(0)
    @Max(23)
    private Integer hour;

    @Min(0)
    @Max(59)
    private Integer minute;

    @Min(0)
    @Max(6)
    private Integer dayOfWeek;

    private boolean active;

    @Size(max = 300)
    private String description;

    private String cronPreview;

    public ScheduleOption getScheduleOption() {
        return scheduleOption;
    }

    public void setScheduleOption(ScheduleOption scheduleOption) {
        this.scheduleOption = scheduleOption;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public String getScheduleName() {
        return scheduleName;
    }

    public void setScheduleName(String scheduleName) {
        this.scheduleName = scheduleName;
    }

    public Integer getHour() {
        return hour;
    }

    public void setHour(Integer hour) {
        this.hour = hour;
    }

    public Integer getMinute() {
        return minute;
    }

    public void setMinute(Integer minute) {
        this.minute = minute;
    }

    public Integer getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(Integer dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCronPreview() {
        return cronPreview;
    }

    public void setCronPreview(String cronPreview) {
        this.cronPreview = cronPreview;
    }
}
