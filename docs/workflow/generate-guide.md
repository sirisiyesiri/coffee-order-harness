# Generate 가이드

승인된 ongoing 계획 문서의 범위만 구현한다.

1. 관련 `design.md`, 정책, 코딩 컨벤션을 읽는다.
2. 재시도라면 이전 실행 로그를 먼저 읽는다.
3. 승인된 태스크를 구현한다.
4. `.\gradlew.bat compileJava`로 빠르게 검증한다.
5. 이번 시도와 선택 이유를 `docs/logs/`에 기록한다.

계획 밖 변경이 필요하면 작업을 멈추고 Plan 단계로 돌아간다. 평가 판정과 design 문서 갱신은 Evaluate 단계에서 수행한다.
