package com.batch.job.definition;

import com.batch.job.JobParameterType;
import com.batch.job.annotation.BatchJobParameterSpec;
import com.batch.job.annotation.ManagedBatchJob;
import org.springframework.stereotype.Component;

@Component
@ManagedBatchJob(
        jobName = "sampleJob",
        displayName = "샘플 배치",
        description = "운영 콘솔 검증용 샘플 Job",
        parameters = {
                @BatchJobParameterSpec(
                        key = "requestName",
                        type = JobParameterType.STRING,
                        required = true,
                        description = "실행 요청자 또는 요청명을 입력합니다.",
                        defaultValue = "ops-console"
                ),
                @BatchJobParameterSpec(
                        key = "targetDate",
                        type = JobParameterType.DATE,
                        required = true,
                        description = "처리 대상 일자입니다.",
                        defaultValue = "2026-04-01"
                ),
                @BatchJobParameterSpec(
                        key = "dryRun",
                        type = JobParameterType.BOOLEAN,
                        description = "체크 시 검증만 수행합니다.",
                        defaultValue = "false"
                )
        }
)
public class SampleJobDefinition {
}
