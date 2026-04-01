# DB 설계서

## 1. Spring Batch 메타 테이블
- `BATCH_JOB_INSTANCE`
- `BATCH_JOB_EXECUTION`
- `BATCH_JOB_EXECUTION_PARAMS`
- `BATCH_STEP_EXECUTION`

## 2. 운영 확장 테이블

### `batch_schedule`
- 목적: Job별 스케줄 저장
- 주요 컬럼: `job_name`, `schedule_name`, `cron_expression`, `timezone`, `active`, `next_fire_time`

### `batch_execution_request_audit`
- 목적: 실행 요청 감사 이력 저장
- 주요 컬럼: `job_name`, `job_execution_id`, `request_type`, `requested_by`, `parameters_json`, `requested_at`

### `batch_execution_control`
- 목적: 중단 요청 상태 저장
- 주요 컬럼: `job_execution_id`, `stop_requested`, `stop_requested_by`, `stop_requested_at`, `stop_completed_at`

### `job_alert_policy`
- 목적: Job별 실패 알림 정책 저장
- 주요 컬럼: `job_name`, `notify_on_failure`, `slack_channel`, `email_recipients`

## 3. 데이터 기준
- 실행 수 기준: `JobExecution`
- 실패 수 기준: `BatchStatus=FAILED`
- 진행률 기준: 완료된 Step 비율
