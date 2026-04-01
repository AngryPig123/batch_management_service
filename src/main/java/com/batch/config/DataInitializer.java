package com.batch.config;

import com.batch.alert.JobAlertPolicy;
import com.batch.alert.JobAlertPolicyRepository;
import com.batch.schedule.BatchSchedule;
import com.batch.schedule.BatchScheduleRepository;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initializeSchedules(BatchScheduleRepository scheduleRepository,
                                                JobAlertPolicyRepository alertPolicyRepository) {
        return args -> {
            if (scheduleRepository.count() > 0) {
                return;
            }

            BatchSchedule schedule = new BatchSchedule();
            schedule.setJobName("sampleJob");
            schedule.setScheduleName("default");
            schedule.setCronExpression("0 */5 * * * *");
            schedule.setTimezone(ZoneId.systemDefault().getId());
            schedule.setActive(true);
            schedule.setDescription("5분 간격 샘플 배치");
            schedule.setCreatedBy("system");
            schedule.setUpdatedBy("system");
            schedule.setNextFireTime(LocalDateTime.now().plusMinutes(5));
            scheduleRepository.save(schedule);

            BatchSchedule settlementSchedule = new BatchSchedule();
            settlementSchedule.setJobName("dailySettlementJob");
            settlementSchedule.setScheduleName("nightly");
            settlementSchedule.setCronExpression("0 0 1 * * *");
            settlementSchedule.setTimezone(ZoneId.systemDefault().getId());
            settlementSchedule.setActive(true);
            settlementSchedule.setDescription("매일 01:00 정산 배치");
            settlementSchedule.setCreatedBy("system");
            settlementSchedule.setUpdatedBy("system");
            settlementSchedule.setNextFireTime(LocalDateTime.now().plusDays(1).withHour(1).withMinute(0).withSecond(0));
            scheduleRepository.save(settlementSchedule);

            JobAlertPolicy policy = new JobAlertPolicy();
            policy.setJobName("dailySettlementJob");
            policy.setNotifyOnFailure(true);
            policy.setSlackChannel("#batch-alerts");
            policy.setEmailRecipients("ops@example.com,dev@example.com");
            alertPolicyRepository.save(policy);
        };
    }
}
