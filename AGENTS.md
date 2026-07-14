# AGENTS.md

이 저장소에서 코딩 에이전트가 따라야 하는 공통 작업 규칙이다.

## 프로젝트

- 이름: `coffee-order`
- 기본 통합 브랜치: `main`
- 빌드: `.\gradlew.bat build`
- 테스트: `.\gradlew.bat test`
- 빠른 검증: `.\gradlew.bat compileJava`

## 필수 흐름

```text
Plan → 사용자 승인 → Generate → Evaluate → 완료 또는 재시도
```

### Plan

- 구현 전에 무엇을, 어떤 방향으로, 어떻게 검증할지 계획한다.
- `docs/dev/ongoing/{task}.md`에 계획을 기록한다.
- `docs/workflow/plan-guide.md`를 따른다.

### 사용자 승인

- 사용자가 계획을 명시적으로 승인하기 전에는 프로젝트 파일을 생성하거나 수정하지 않는다.
- 계획 범위가 달라지면 다시 승인받는다.

### Generate

- 승인된 계획의 범위만 구현한다.
- 빠른 검증을 실행하고 시도를 `docs/logs/`에 기록한다.
- `docs/workflow/generate-guide.md`를 따른다.

### Evaluate

- 자동 테스트와 계획·정책·컨벤션 준수를 모두 확인한다.
- 통과하면 `design.md`를 갱신하고 ongoing 문서를 changes로 이동한다.
- `docs/workflow/evaluate-guide.md`를 따른다.

## 실패 루프

- 같은 접근으로 보완할 수 있으면 Generate와 Evaluate를 다시 수행한다.
- 접근 자체가 바뀌면 Plan으로 돌아가 사용자 승인을 다시 받는다.
- 같은 방식으로 3회 연속 실패하면 중단하고 증거와 함께 보고한다.

## 컨텍스트 맵

| 상황 | 먼저 읽을 문서 |
|---|---|
| 계획 작성 | `docs/workflow/plan-guide.md` |
| 코드·파일 생성 | `docs/workflow/generate-guide.md`, `docs/code-convention.md` |
| 결과 평가 | `docs/workflow/evaluate-guide.md` |
| 문서 상태 관리 | `docs/dev-doc-guide.md` |
| 시도와 증거 기록 | `docs/logs-guide.md` |
| 비즈니스 규칙 | `docs/policy/` |

## 안전 규칙

- 커밋, 푸시, 병합, 배포는 사용자가 명시적으로 요청한 경우에만 수행한다.
- 데이터 삭제, 마이그레이션, 운영 설정 변경은 실행 전에 확인한다.
- 비밀값을 코드, 문서, 로그에 기록하지 않는다.
- 기존 사용자 변경과 관련 없는 파일은 수정하지 않는다.
- 권한 우회 옵션을 기본값으로 사용하지 않는다.
