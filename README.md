# Batch Management Service

기업 내부 운영 환경을 위한 Batch Management Service 프로젝트다.  
Spring Boot, Spring Batch, Spring Security, Thymeleaf, Chart.js 기반으로 구성되어 있으며, 배치 조회/실행/중단/재실행/스케줄/통계/권한 제어/실행 이력 추적까지 포함한다.

## 1. 프로젝트 목적

이 프로젝트의 목표는 다음과 같다.

- 운영자가 배치 상태를 한눈에 파악할 수 있어야 한다.
- 개발자가 권한 범위 내에서 배치를 직접 실행할 수 있어야 한다.
- 관리자가 실행, 스케줄, 중단, 재실행, 실패 대응을 중앙에서 통제할 수 있어야 한다.
- 유지보수 인력이 신규 Job을 적은 수정으로 추가할 수 있어야 한다.

## 2. 사용된 사용자 프롬프트 요약

이 프로젝트는 아래 요구 흐름을 기준으로 단계적으로 확장되었다.

### 2.1 초기 설계 프롬프트
- PM / BE / FE 역할 분리
- 기업용 Batch Management Service 설계
- 필수 기능:
  - 배치 목록 조회
  - 배치 상세 조회
  - 배치 스케줄 설정
  - 배치 실행 중단
  - 배치 재실행

### 2.2 기술 버전 전환 프롬프트
- Spring Boot 3.5.x 기준으로 프로젝트 코드 작업
- Spring Batch + Thymeleaf 기반 실제 동작 골격 생성

### 2.3 동적 Job Parameter 프롬프트
- Job마다 서로 다른 Parameter 구조 지원
- Custom Annotation 기반 Job Parameter 선언
- Annotation -> Metadata -> UI -> Execution 흐름 구현
- 화면에서 동적 파라미터 입력 폼 생성

### 2.4 관리자 대시보드 / UI 고도화 프롬프트
- 카드형 메인 대시보드
- 로그인 UI placeholder
- Job 상태 카드
- Cron 추상화 스케줄 UX

### 2.5 로그인 및 권한 프롬프트
- Spring Security 적용
- in-memory 계정
- `ADMIN`, `DEVELOPER`, `GUEST` 역할 분리
- Chart.js 기반 기간별 통계 차트
- 권한별 메뉴/버튼/접근 제어

### 2.6 운영 시스템 수준 보완 프롬프트
- 실행 이력 및 로그 추적
- 실패 원인 조회
- 실행 요청 감사 이력
- 중단 요청 상태 기록
- 다중 스케줄 구조
- 신규 Job 자동 등록 검증

### 2.7 운영 UX 추가 프롬프트
- 실행 상태 실시간 반영
- 진행률 표시
- 실패 알림 훅
- Job 검색/필터
- 파라미터 기본값/이전 실행값 불러오기
- 차트 drill-down

### 2.8 납품 문서 프롬프트
- 고객 납품 수준 문서 세트 작성
- 운영/배포/유지보수/신규 Job 추가 가이드 작성

## 3. 단계별 구현 설명

## Step 1. 기본 프로젝트 골격

초기 단계에서는 Spring Boot 프로젝트를 실행 가능한 형태로 올리는 데 집중했다.

포함 내용:

- Gradle 기반 Spring Boot 프로젝트 설정
- Spring Batch 기본 Job/Step 샘플 구성
- Thymeleaf 기반 화면 렌더링 구조
- H2 기반 메타데이터 저장

핵심 파일:

- `build.gradle`
- `src/main/java/com/batch/BatchManagementApplication.java`
- `src/main/java/com/batch/config/BatchAdminConfig.java`

## Step 2. 기본 배치 관리 기능

필수 요구사항인 배치 목록, 상세, 실행, 재실행, 중단, 스케줄 저장을 넣었다.

포함 내용:

- Job 목록 조회
- Job 상세 조회
- 실행 이력 조회
- 수동 실행 / 재실행 / 중단 요청
- 스케줄 저장 및 조회

핵심 파일:

- `src/main/java/com/batch/web/ViewJobController.java`
- `src/main/java/com/batch/web/ApiJobController.java`
- `src/main/java/com/batch/execution/ExecutionControlService.java`
- `src/main/java/com/batch/schedule/ScheduleService.java`

## Step 3. 동적 Job Parameter 구조

Job마다 파라미터 구조가 다를 수 있도록 선언형 메타데이터 구조를 추가했다.

포함 내용:

- `@ManagedBatchJob`
- `@BatchJobParameterSpec`
- Job Parameter type, required, description, default value
- 동적 폼 생성
- 타입 안전한 JobParameters 변환

핵심 파일:

- `src/main/java/com/batch/job/annotation/ManagedBatchJob.java`
- `src/main/java/com/batch/job/annotation/BatchJobParameterSpec.java`
- `src/main/java/com/batch/job/JobMetadataRegistry.java`
- `src/main/java/com/batch/execution/JobParameterMapper.java`

## Step 4. 관리자 대시보드와 운영 UI

운영 친화성을 위해 메인 화면을 대시보드 중심으로 개편했다.

포함 내용:

- KPI 카드
- Job 상태 카드
- 최근 실행 목록
- Chart.js 통계 차트
- Cron 추상화 스케줄 입력

핵심 파일:

- `src/main/java/com/batch/dashboard/DashboardQueryService.java`
- `src/main/java/com/batch/dashboard/DashboardChartService.java`
- `src/main/resources/templates/dashboard/index.html`

## Step 5. 로그인과 권한 제어

운영 사용자 역할을 명확히 구분하기 위해 Spring Security를 도입했다.

역할:

- `GUEST`: 대시보드만 조회
- `DEVELOPER`: 대시보드 + Job 실행
- `ADMIN`: 전체 기능

포함 내용:

- 로그인/로그아웃
- URL 권한 제어
- 서비스 메서드 보안
- Thymeleaf `sec:authorize` 기반 UI 제어

핵심 파일:

- `src/main/java/com/batch/security/SecurityConfig.java`
- `src/main/java/com/batch/security/AuthController.java`
- `src/main/java/com/batch/security/SecurityViewAdvice.java`
- `src/main/resources/templates/auth/login.html`

## Step 6. 운영 안정성 보강

실제 운영 환경에서 문제 추적과 제어가 가능하도록 실행 추적과 감사 구조를 추가했다.

포함 내용:

- 실행 요청 감사 이력 저장
- 요청자 / 요청 시각 / 원본 파라미터 저장
- 중단 요청 상태 저장
- 실행 상세 실패 메시지 강화
- step별 exit description 표시
- 다중 스케줄 저장 구조

핵심 파일:

- `src/main/java/com/batch/execution/ExecutionRequestAudit.java`
- `src/main/java/com/batch/execution/ExecutionControlRecord.java`
- `src/main/java/com/batch/execution/ExecutionQueryService.java`
- `src/main/java/com/batch/schedule/BatchSchedule.java`

## Step 7. 실시간 운영 UX 강화

운영자가 현재 상태를 빠르게 파악할 수 있도록 실시간 요소를 추가했다.

포함 내용:

- 실행 상태 polling API
- 진행률(완료 Step 비율) 표시
- 차트 drill-down
- Job 검색 / 상태 필터 / 그룹 필터
- 파라미터 기본값
- 이전 실행 값 불러오기
- 권한 부족 안내 메시지

핵심 파일:

- `src/main/java/com/batch/execution/ExecutionStatusView.java`
- `src/main/java/com/batch/execution/ExecutionProgressView.java`
- `src/main/resources/templates/executions/detail.html`
- `src/main/resources/templates/jobs/detail.html`
- `src/main/resources/templates/jobs/list.html`

## Step 8. 실패 알림 구조

장애를 대시보드 외부에서도 인지할 수 있도록 알림 정책 구조를 추가했다.

포함 내용:

- Job별 실패 알림 정책 저장
- 실패 발생 시 알림 훅 호출
- 현재는 로그 기반 시뮬레이션
- 향후 Slack/Email Adapter 확장 가능

핵심 파일:

- `src/main/java/com/batch/alert/JobAlertPolicy.java`
- `src/main/java/com/batch/alert/FailureAlertService.java`
- `src/main/java/com/batch/alert/BatchFailureAlertListener.java`

## Step 9. 신규 Job 확장 구조 완성

신규 Job이 정의만 추가되면 전체 화면과 실행 흐름에 반영되도록 설계했다.

포함 내용:

- Annotation 기반 자동 스캔
- Job Bean / 정의 클래스 불일치 시 기동 실패
- 대시보드/차트/목록/상세 자동 반영

핵심 파일:

- `src/main/java/com/batch/job/JobMetadataRegistry.java`
- `src/main/java/com/batch/job/JobRegistrationValidator.java`

## 4. 현재 제공 기능 목록

- 로그인/로그아웃
- 역할 기반 접근 제어
- 대시보드 KPI
- Chart.js 기간별 통계 차트
- Job 검색/필터
- Job 목록/상세
- 동적 Parameter 입력 폼
- 기본값 표시
- 이전 실행 파라미터 불러오기
- 수동 실행
- 재실행
- 중단 요청
- 실행 상태 polling
- 진행률 표시
- 실행 요청 감사 이력
- 실패 메시지 및 Step 로그 요약
- 다중 스케줄 저장/조회
- 실패 알림 정책 구조

## 5. 프로젝트 디렉터리 설명

### 애플리케이션 코드
- `src/main/java/com/batch/config`
  - Batch Job/Step 설정, 초기 데이터
- `src/main/java/com/batch/security`
  - 로그인/권한
- `src/main/java/com/batch/dashboard`
  - KPI/차트 집계
- `src/main/java/com/batch/job`
  - Job 메타데이터 및 자동 등록
- `src/main/java/com/batch/execution`
  - 실행/재실행/중단/이력/감사/상태 조회
- `src/main/java/com/batch/schedule`
  - 스케줄 저장/조회
- `src/main/java/com/batch/alert`
  - 실패 알림 정책 및 알림 훅
- `src/main/java/com/batch/web`
  - Thymeleaf/REST Controller

### 템플릿
- `src/main/resources/templates/auth`
- `src/main/resources/templates/dashboard`
- `src/main/resources/templates/jobs`
- `src/main/resources/templates/executions`

### 납품 문서
- `delivery/`

## 6. 실행 방법

### 테스트
```powershell
.\gradlew.bat test
```

### 실행
```powershell
.\gradlew.bat bootRun
```

### 로그인 계정
- `admin / admin123`
- `dev / dev123`
- `guest / guest123`

## 7. 신규 Job 추가는 어디를 보면 되는가

신규 Job 추가 절차는 납품 문서에 상세히 정리되어 있다.

가장 먼저 볼 문서:

- [delivery/06_Maintenance/신규Job추가가이드.md](./delivery/06_Maintenance/신규Job추가가이드.md)

핵심 작업은 아래 2가지다.

1. `src/main/java/com/batch/job/definition`에 정의 클래스 추가
2. `src/main/java/com/batch/config/BatchAdminConfig.java`에 실제 Job Bean 추가

자동 반영되는 영역:

- Job 목록
- Job 상세
- 실행 파라미터 폼
- 대시보드 Job 카드
- 차트 대상 Job 목록

## 8. 향후 고도화 후보

- Slack Webhook / SMTP 실제 연동
- SSE 기반 실시간 상태 반영
- 예약 실행 / 실행 대기열
- 스케줄 충돌 자동 감지
- Quartz 도입
- LDAP / SSO 연동

## 9. 참고 문서

- 납품 문서 시작점: [delivery/README.md](./delivery/README.md)
- 운영 매뉴얼: [delivery/02_Operations/운영자매뉴얼.md](./delivery/02_Operations/운영자매뉴얼.md)
- 신규 Job 추가: [delivery/06_Maintenance/신규Job추가가이드.md](./delivery/06_Maintenance/신규Job추가가이드.md)
