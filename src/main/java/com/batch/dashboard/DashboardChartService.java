package com.batch.dashboard;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.temporal.TemporalAdjusters;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.stereotype.Service;

@Service
public class DashboardChartService {

    private final JobExplorer jobExplorer;

    public DashboardChartService(JobExplorer jobExplorer) {
        this.jobExplorer = jobExplorer;
    }

    public ChartResponseView getExecutionChart(String jobName, ChartRangeType rangeType, Integer size, Integer year) {
        int windowSize = defaultWindow(rangeType, size);
        LocalDate today = LocalDate.now();
        Map<String, Counter> buckets = initializeBuckets(rangeType, windowSize, year, today);

        List<JobExecution> executions = jobExplorer.getJobInstances(jobName, 0, Integer.MAX_VALUE).stream()
                .flatMap(instance -> jobExplorer.getJobExecutions(instance).stream())
                .toList();

        for (JobExecution execution : executions) {
            LocalDateTime startTime = execution.getStartTime();
            if (startTime == null) {
                continue;
            }
            String bucketKey = resolveBucketKey(rangeType, startTime.toLocalDate(), year);
            Counter counter = buckets.get(bucketKey);
            if (counter == null) {
                continue;
            }
            counter.executions++;
            if (execution.getStatus() == BatchStatus.FAILED) {
                counter.failures++;
            }
        }

        List<String> labels = new ArrayList<>(buckets.keySet());
        List<Long> executionData = buckets.values().stream().map(counter -> counter.executions).toList();
        List<Long> failureData = buckets.values().stream().map(counter -> counter.failures).toList();
        long totalExecutions = executionData.stream().mapToLong(Long::longValue).sum();
        long totalFailures = failureData.stream().mapToLong(Long::longValue).sum();
        double failureRate = totalExecutions == 0 ? 0D : (totalFailures * 100.0D) / totalExecutions;

        return new ChartResponseView(
                jobName,
                rangeType,
                title(rangeType, windowSize, year),
                labels,
                List.of(
                        new ChartDatasetView("실행 수", executionData, "rgba(31, 75, 153, 0.55)", "#1f4b99"),
                        new ChartDatasetView("실패 수", failureData, "rgba(217, 83, 79, 0.55)", "#d9534f")
                ),
                new ChartSummaryView(totalExecutions, totalFailures, Math.round(failureRate * 10.0D) / 10.0D)
        );
    }

    private Map<String, Counter> initializeBuckets(ChartRangeType type, int size, Integer year, LocalDate today) {
        Map<String, Counter> buckets = new LinkedHashMap<>();
        switch (type) {
            case DAY -> {
                for (int i = size - 1; i >= 0; i--) {
                    LocalDate date = today.minusDays(i);
                    buckets.put(date.getMonthValue() + "/" + date.getDayOfMonth(), new Counter());
                }
            }
            case WEEK -> {
                WeekFields weekFields = WeekFields.ISO;
                LocalDate base = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                for (int i = size - 1; i >= 0; i--) {
                    LocalDate week = base.minusWeeks(i);
                    buckets.put(week.getYear() + "-W" + week.get(weekFields.weekOfWeekBasedYear()), new Counter());
                }
            }
            case MONTH -> {
                LocalDate base = today.withDayOfMonth(1);
                for (int i = size - 1; i >= 0; i--) {
                    LocalDate month = base.minusMonths(i);
                    buckets.put(month.getYear() + "-" + String.format("%02d", month.getMonthValue()), new Counter());
                }
            }
            case YEAR -> {
                for (int month = 1; month <= 12; month++) {
                    buckets.put(Month.of(month).name().substring(0, 3), new Counter());
                }
            }
        }
        return buckets;
    }

    private String resolveBucketKey(ChartRangeType type, LocalDate date, Integer year) {
        return switch (type) {
            case DAY -> date.getMonthValue() + "/" + date.getDayOfMonth();
            case WEEK -> {
                WeekFields weekFields = WeekFields.ISO;
                yield date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).getYear()
                        + "-W" + date.get(weekFields.weekOfWeekBasedYear());
            }
            case MONTH -> date.getYear() + "-" + String.format("%02d", date.getMonthValue());
            case YEAR -> date.getYear() == (year != null ? year : LocalDate.now().getYear())
                    ? Month.of(date.getMonthValue()).name().substring(0, 3)
                    : null;
        };
    }

    private int defaultWindow(ChartRangeType type, Integer size) {
        if (size != null && size > 0) {
            return size;
        }
        return switch (type) {
            case DAY -> 7;
            case WEEK -> 4;
            case MONTH -> 12;
            case YEAR -> 12;
        };
    }

    private String title(ChartRangeType type, int size, Integer year) {
        return switch (type) {
            case DAY -> "최근 " + size + "일 실행/실패 추이";
            case WEEK -> "최근 " + size + "주 실행/실패 추이";
            case MONTH -> "최근 " + size + "개월 실행/실패 추이";
            case YEAR -> (year != null ? year : LocalDate.now().getYear()) + "년 월별 실행/실패 추이";
        };
    }

    private static final class Counter {
        private long executions;
        private long failures;
    }
}
