package com.batch.job.definition;

import com.batch.job.JobParameterType;
import com.batch.job.annotation.BatchJobParameterSpec;
import com.batch.job.annotation.ManagedBatchJob;
import org.springframework.stereotype.Component;

@Component
@ManagedBatchJob(
        jobName = "dailySettlementJob",
        displayName = "일 마감 정산 배치",
        description = "정산 기준일의 집계와 마감 처리를 수행합니다.",
        jobGroup = "FINANCE",
        parameters = {
                @BatchJobParameterSpec(
                        key = "settlementDate",
                        type = JobParameterType.DATE,
                        required = true,
                        description = "정산 기준일입니다.",
                        defaultValue = "2026-04-01"
                ),
                @BatchJobParameterSpec(
                        key = "tenantId",
                        type = JobParameterType.LONG,
                        required = true,
                        description = "실행 대상 테넌트 ID입니다.",
                        defaultValue = "1000"
                ),
                @BatchJobParameterSpec(
                        key = "includeClosedAccounts",
                        type = JobParameterType.BOOLEAN,
                        description = "휴면/해지 계정 포함 여부입니다.",
                        defaultValue = "false"
                )
        }
)
public class DailySettlementJobDefinition {
}
