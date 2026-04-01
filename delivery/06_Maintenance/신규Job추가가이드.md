# 신규 Job 추가 가이드

## 1. 목적
이 문서는 현재 프로젝트에 새로운 Batch Job을 추가하는 표준 절차를 설명한다.

목표는 다음과 같다.

- 기존 코드 수정 범위를 최소화한다.
- 메타데이터, 실행, 대시보드, 권한, 운영 문서까지 일관되게 반영한다.
- 개발자와 유지보수 인력이 동일 절차로 신규 Job을 추가할 수 있게 한다.

---

## 2. 현재 구조 요약

신규 Job 추가 시 관련되는 핵심 위치는 다음과 같다.

- Job 정의 메타데이터
  - `src/main/java/com/batch/job/annotation`
  - `src/main/java/com/batch/job/definition`
- 실제 Spring Batch Job/Step Bean
  - `src/main/java/com/batch/config/BatchAdminConfig.java`
- 메타 자동 등록 검증
  - `src/main/java/com/batch/job/JobMetadataRegistry.java`
  - `src/main/java/com/batch/job/JobRegistrationValidator.java`
- 실행/이력/대시보드 반영
  - 별도 수작업 없이 `jobName` 기준 자동 반영
- 초기 스케줄/알림 정책 샘플
  - `src/main/java/com/batch/config/DataInitializer.java`

핵심 원칙:

1. `Job Bean 이름`과 `@ManagedBatchJob.jobName`은 반드시 같아야 한다.
2. 실행 파라미터는 annotation으로 정의한다.
3. 목록/상세/대시보드/차트는 메타데이터와 Batch 메타 테이블 기준으로 자동 반영된다.

---

## 3. 작업 순서 개요

신규 Job 추가는 아래 순서로 진행한다.

1. Job 요구사항 정의
2. Parameter 메타데이터 정의 클래스 생성
3. 실제 Spring Batch Job/Step Bean 추가
4. 필요 시 초기 스케줄/알림 정책 추가
5. 실행/상세/대시보드 반영 확인
6. 테스트 작성 및 검증
7. 운영 문서 갱신

---

## 4. Step 1: Job 요구사항 정의

먼저 아래를 확정한다.

- Job 이름
- 화면 표시명
- 설명
- 그룹
- 병렬 실행 허용 여부
- 재시작 가능 여부
- 실행 파라미터 목록
- 기본 스케줄 필요 여부
- 실패 알림 필요 여부

예시:

- Job 이름: `customerCleanupJob`
- 표시명: `고객 데이터 정리 배치`
- 그룹: `BATCH`
- 파라미터:
  - `targetDate` / DATE / required / 기본값 `2026-04-01`
  - `tenantId` / LONG / required / 기본값 `1000`
  - `dryRun` / BOOLEAN / optional / 기본값 `false`

---

## 5. Step 2: Job 메타데이터 정의 클래스 추가

위치:

- `src/main/java/com/batch/job/definition`

예시 파일:

- `CustomerCleanupJobDefinition.java`

예시 코드:

```java
package com.batch.job.definition;

import com.batch.job.JobParameterType;
import com.batch.job.annotation.BatchJobParameterSpec;
import com.batch.job.annotation.ManagedBatchJob;
import org.springframework.stereotype.Component;

@Component
@ManagedBatchJob(
        jobName = "customerCleanupJob",
        displayName = "고객 데이터 정리 배치",
        description = "기준일 이전 불필요 고객 데이터를 정리합니다.",
        jobGroup = "BATCH",
        parameters = {
                @BatchJobParameterSpec(
                        key = "targetDate",
                        type = JobParameterType.DATE,
                        required = true,
                        description = "정리 기준일",
                        defaultValue = "2026-04-01"
                ),
                @BatchJobParameterSpec(
                        key = "tenantId",
                        type = JobParameterType.LONG,
                        required = true,
                        description = "대상 테넌트 ID",
                        defaultValue = "1000"
                ),
                @BatchJobParameterSpec(
                        key = "dryRun",
                        type = JobParameterType.BOOLEAN,
                        description = "실제 삭제 없이 검증만 수행",
                        defaultValue = "false"
                )
        }
)
public class CustomerCleanupJobDefinition {
}
```

주의:

- 이 클래스는 반드시 `@Component`여야 한다.
- `jobName`은 실제 Job Bean 이름과 동일해야 한다.
- 파라미터 타입과 기본값은 화면/실행 검증에 직접 사용된다.

---

## 6. Step 3: 실제 Spring Batch Job Bean 추가

위치:

- `src/main/java/com/batch/config/BatchAdminConfig.java`

추가해야 하는 것:

1. Step Bean
2. Job Bean

예시:

```java
@Bean
public Job customerCleanupJob(JobRepository jobRepository,
                              JobParametersIncrementer defaultIncrementer,
                              Step customerCleanupValidationStep,
                              Step customerCleanupStep,
                              Step customerCleanupSummaryStep) {
    return new JobBuilder("customerCleanupJob", jobRepository)
            .incrementer(defaultIncrementer)
            .start(customerCleanupValidationStep)
            .next(customerCleanupStep)
            .next(customerCleanupSummaryStep)
            .build();
}

@Bean
public Step customerCleanupValidationStep(JobRepository jobRepository,
                                          PlatformTransactionManager transactionManager) {
    return new StepBuilder("customerCleanupValidationStep", jobRepository)
            .tasklet((contribution, chunkContext) -> RepeatStatus.FINISHED, transactionManager)
            .build();
}
```

권장 패턴:

- `Validation Step`
- `Main Processing Step`
- `Summary/Post Step`

이 패턴을 지키면 실행 이력과 진행률 표시가 일관된다.

---

## 7. Step 4: 신규 Job 자동 등록 확인

현재 프로젝트는 시작 시 아래 검증을 수행한다.

- `@ManagedBatchJob`로 선언된 정의가 존재하는가
- 동일 이름의 Spring Batch `Job` Bean이 존재하는가

검증 위치:

- `src/main/java/com/batch/job/JobRegistrationValidator.java`

따라서 다음 둘 중 하나가 누락되면 애플리케이션이 기동 실패한다.

1. 정의 클래스는 있는데 Job Bean이 없는 경우
2. Job Bean은 있는데 정의 클래스가 없는 경우

이 구조 덕분에 운영 반영 전에 누락을 조기 발견할 수 있다.

---

## 8. Step 5: 스케줄 초기값이 필요하면 추가

위치:

- `src/main/java/com/batch/config/DataInitializer.java`

예시:

```java
BatchSchedule schedule = new BatchSchedule();
schedule.setJobName("customerCleanupJob");
schedule.setScheduleName("nightly");
schedule.setCronExpression("0 30 2 * * *");
schedule.setTimezone(ZoneId.systemDefault().getId());
schedule.setActive(true);
schedule.setDescription("매일 02:30 고객 정리 배치");
schedule.setCreatedBy("system");
schedule.setUpdatedBy("system");
schedule.setNextFireTime(LocalDateTime.now().plusDays(1).withHour(2).withMinute(30).withSecond(0));
scheduleRepository.save(schedule);
```

운영 정책상 기본 스케줄이 없다면 이 단계는 생략 가능하다.

---

## 9. Step 6: 실패 알림 정책이 필요하면 추가

위치:

- `src/main/java/com/batch/config/DataInitializer.java`

예시:

```java
JobAlertPolicy policy = new JobAlertPolicy();
policy.setJobName("customerCleanupJob");
policy.setNotifyOnFailure(true);
policy.setSlackChannel("#batch-alerts");
policy.setEmailRecipients("ops@example.com");
alertPolicyRepository.save(policy);
```

중요 Job이면 기본 알림 정책을 같이 넣는 것을 권장한다.

---

## 10. Step 7: 화면 자동 반영 확인

신규 Job이 정상 추가되면 아래 화면에 자동 반영된다.

- 대시보드 Job 카드
- Job 목록
- Job 상세
- 실행 파라미터 폼
- 차트 조회 Job 선택 목록

자동 반영 조건:

- `@ManagedBatchJob` 메타데이터 존재
- 실제 Job Bean 존재
- 애플리케이션 정상 기동

확인 항목:

1. 대시보드에서 Job 카드가 보이는가
2. Job 목록에서 그룹/상태 필터가 동작하는가
3. 상세 화면에서 파라미터 폼이 생성되는가
4. 기본값이 입력되어 있는가
5. 실행 후 이력/감사 정보가 남는가

---

## 11. Step 8: 테스트 작성

최소 권장 테스트:

1. 파라미터 변환 테스트
- 필수값 누락 검증
- 날짜/숫자/boolean 변환 검증

2. 실행 서비스 테스트
- Validation 예외 재전달
- Job 이름 불일치 시 실패

3. 컨텍스트 로딩 테스트
- 신규 Job 정의/Bean 추가 후 기동 성공

4. 수동 시나리오 테스트
- 로그인
- Job 조회
- 수동 실행
- 실행 상세 조회
- 실패 알림 정책 로그 확인

---

## 12. Step 9: 운영 문서 갱신

신규 Job 추가 후 반드시 아래 문서를 갱신한다.

- `delivery/01_Design/기능명세서.md`
- `delivery/01_Design/화면설계서.md`
- `delivery/01_Design/API명세서.md` (필요 시)
- `delivery/02_Operations/운영자매뉴얼.md`
- `delivery/02_Operations/스케줄운영가이드.md`
- `delivery/02_Operations/알림운영가이드.md`
- `delivery/05_Source/release-note.md`

운영자에게 중요한 정보:

- Job 목적
- 기본 스케줄
- 필수 파라미터
- 실패 시 확인해야 할 항목

---

## 13. 신규 Job 추가 체크리스트

### 코드
- [ ] `job/definition`에 정의 클래스 추가
- [ ] `BatchAdminConfig`에 Job Bean 추가
- [ ] Step Bean 추가
- [ ] 필요 시 초기 스케줄 추가
- [ ] 필요 시 알림 정책 추가

### 검증
- [ ] 애플리케이션 기동 성공
- [ ] 대시보드 노출 확인
- [ ] 목록/상세 노출 확인
- [ ] 수동 실행 성공
- [ ] 실행 상세 감사 이력 확인
- [ ] 실패 시 알림 로그 확인

### 문서
- [ ] 기능 명세 갱신
- [ ] 운영 매뉴얼 갱신
- [ ] 릴리스 노트 갱신

---

## 14. 흔한 실수

1. `jobName` 불일치
- 정의 클래스의 `jobName`과 Job Bean 이름이 다르면 기동 실패

2. 파라미터 타입/기본값 불일치
- DATE 타입인데 기본값이 `2026/04/01`이면 검증 실패 가능

3. Step 이름 중복
- 진행률/이력 분석 시 혼란 발생

4. 알림 정책 누락
- 중요 Job인데 실패 시 운영자가 화면에서만 확인 가능

5. 운영 문서 미갱신
- 운영팀이 신규 Job 사용법을 모르게 됨

---

## 15. 권장 개발 규칙

- Job 이름은 명확한 도메인 용어 사용
- Step 이름은 `validation`, `processing`, `summary` 패턴 유지
- 파라미터는 최소 개수만 노출
- 기본값은 운영 안전한 값으로 설정
- 중요 Job은 반드시 알림 정책 포함

---

## 16. 결론

현재 구조에서는 신규 Job 추가 시 핵심 작업은 2개다.

1. `정의 클래스 추가`
2. `실제 Job Bean 추가`

나머지 대시보드, 실행 폼, 이력, 차트, 감사 구조는 대부분 자동으로 따라온다.

즉, 이 프로젝트는 “신규 Job 추가 시 코드 수정 최소화”를 목표로 설계되어 있으며, 신규 Job은 위 절차를 따르면 안정적으로 확장할 수 있다.
