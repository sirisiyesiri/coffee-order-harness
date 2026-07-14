# 개발 문서 가이드

문서의 위치가 작업 상태를 나타낸다.

```text
docs/dev/ongoing/{task}.md
docs/dev/{concept}/{feature}/design.md
docs/dev/{concept}/{feature}/changes/001-{task}.md
```

- `ongoing/`: 승인 대기 또는 진행 중인 작업이다.
- `design.md`: 기능의 현재 최종 동작만 담는 진실의 원천이다.
- `changes/`: 완료된 작업의 변경 기록이며 수정하지 않는다.

작업 시작 시 `docs/templates/ongoing.md`를 복사한다. 평가 통과 시 design을 갱신하고, changes 폴더에서 가장 큰 번호에 1을 더해 ongoing 문서를 이동한다.

