# API 명세서

## 대시보드 API
- `GET /api/dashboard/summary`
  - 목적: KPI/최근 실행 조회
- `GET /api/dashboard/charts/executions`
  - 파라미터: `jobName`, `rangeType`, `size`, `year`
  - 목적: 차트 집계 조회

## Job API
- `GET /api/jobs`
- `GET /api/jobs/{jobName}/executions`
- `POST /api/jobs/{jobName}/executions`
- `POST /api/jobs/{jobName}/rerun`
- `POST /api/jobs/{jobName}/schedules`
- `PUT /api/jobs/{jobName}/schedules`

## Execution API
- `GET /api/executions/{executionId}`
- `GET /api/executions/{executionId}/status`
- `POST /api/executions/{executionId}/stop`
- `POST /api/executions/{executionId}/restart`

## 보안
- 대시보드 API: 인증 사용자
- 실행 API: `ADMIN`, `DEVELOPER`
- 중단/재시작/스케줄 API: `ADMIN`
