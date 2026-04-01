package com.batch.schedule;

import java.time.LocalDateTime;
import java.time.ZoneId;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ScheduleService {

    private final BatchScheduleRepository repository;

    public ScheduleService(BatchScheduleRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public BatchSchedule getSchedule(String jobName) {
        return repository.findFirstByJobNameAndActiveTrueOrderByUpdatedAtDesc(jobName).orElse(null);
    }

    @Transactional(readOnly = true)
    public java.util.List<BatchSchedule> getSchedules(String jobName) {
        return repository.findAllByJobNameOrderByCreatedAtDesc(jobName);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public BatchSchedule save(String jobName, BatchScheduleForm form, String actor) {
        ScheduleCommand command = toCommand(form);
        CronExpression cronExpression = CronExpression.parse(command.cronExpression());
        ZoneId zoneId = ZoneId.of(command.timezone());

        BatchSchedule schedule = new BatchSchedule();
        schedule.setJobName(jobName);
        schedule.setScheduleName(form.getScheduleName());
        schedule.setCronExpression(command.cronExpression());
        schedule.setTimezone(command.timezone());
        schedule.setActive(command.active());
        schedule.setDescription(command.description());
        schedule.setUpdatedBy(actor);
        schedule.setCreatedBy(actor);
        schedule.setNextFireTime(LocalDateTime.from(cronExpression.next(LocalDateTime.now(zoneId))));
        return repository.save(schedule);
    }

    public BatchScheduleForm toForm(BatchSchedule schedule) {
        BatchScheduleForm form = new BatchScheduleForm();
        if (schedule == null) {
            form.setScheduleOption(ScheduleOption.EVERY_5_MINUTES);
            form.setTimezone(ZoneId.systemDefault().getId());
            form.setScheduleName("default");
            form.setHour(3);
            form.setMinute(0);
            form.setDayOfWeek(1);
            form.setActive(true);
            form.setCronPreview("0 */5 * * * *");
            return form;
        }
        applyCron(schedule.getCronExpression(), form);
        form.setTimezone(schedule.getTimezone());
        form.setScheduleName(schedule.getScheduleName());
        form.setActive(schedule.isActive());
        form.setDescription(schedule.getDescription());
        form.setCronPreview(schedule.getCronExpression());
        return form;
    }

    public SchedulePresentation preview(BatchScheduleForm form) {
        try {
            ScheduleCommand command = toCommand(form);
            return new SchedulePresentation(toLabel(form), command.cronExpression());
        } catch (RuntimeException ex) {
            return new SchedulePresentation("스케줄을 완성하면 Cron 미리보기가 표시됩니다.", "-");
        }
    }

    private ScheduleCommand toCommand(BatchScheduleForm form) {
        validateForm(form);
        String cronExpression = switch (form.getScheduleOption()) {
            case EVERY_5_MINUTES -> "0 */5 * * * *";
            case DAILY -> String.format("0 %d %d * * *", form.getMinute(), form.getHour());
            case WEEKLY -> String.format("0 %d %d * * %d", form.getMinute(), form.getHour(), form.getDayOfWeek());
        };
        form.setCronPreview(cronExpression);
        return new ScheduleCommand(cronExpression, form.getTimezone(), form.isActive(), form.getDescription());
    }

    private String toLabel(BatchScheduleForm form) {
        return switch (form.getScheduleOption()) {
            case EVERY_5_MINUTES -> "5분마다 실행";
            case DAILY -> String.format("매일 %02d:%02d 실행", form.getHour(), form.getMinute());
            case WEEKLY -> String.format("매주 %s %02d:%02d 실행", dayLabel(form.getDayOfWeek()), form.getHour(), form.getMinute());
        };
    }

    private String dayLabel(Integer dayOfWeek) {
        return switch (dayOfWeek) {
            case 0 -> "일요일";
            case 1 -> "월요일";
            case 2 -> "화요일";
            case 3 -> "수요일";
            case 4 -> "목요일";
            case 5 -> "금요일";
            case 6 -> "토요일";
            default -> throw new IllegalArgumentException("요일 값이 올바르지 않습니다.");
        };
    }

    private void validateForm(BatchScheduleForm form) {
        if (form.getScheduleOption() == null) {
            throw new IllegalArgumentException("스케줄 옵션이 필요합니다.");
        }
        ZoneId.of(form.getTimezone());
        if (form.getScheduleOption() == ScheduleOption.DAILY || form.getScheduleOption() == ScheduleOption.WEEKLY) {
            if (form.getHour() == null || form.getMinute() == null) {
                throw new IllegalArgumentException("시간과 분을 선택해야 합니다.");
            }
        }
        if (form.getScheduleOption() == ScheduleOption.WEEKLY && form.getDayOfWeek() == null) {
            throw new IllegalArgumentException("요일을 선택해야 합니다.");
        }
    }

    private void applyCron(String cronExpression, BatchScheduleForm form) {
        String[] parts = cronExpression.split(" ");
        if (parts.length != 6) {
            throw new IllegalArgumentException("지원하지 않는 cron 형식입니다.");
        }
        if ("*/5".equals(parts[1])) {
            form.setScheduleOption(ScheduleOption.EVERY_5_MINUTES);
            form.setHour(3);
            form.setMinute(0);
            form.setDayOfWeek(1);
            return;
        }
        form.setMinute(Integer.parseInt(parts[1]));
        form.setHour(Integer.parseInt(parts[2]));
        if (!"*".equals(parts[5])) {
            form.setScheduleOption(ScheduleOption.WEEKLY);
            form.setDayOfWeek(Integer.parseInt(parts[5]));
            return;
        }
        form.setScheduleOption(ScheduleOption.DAILY);
        form.setDayOfWeek(1);
    }
}
