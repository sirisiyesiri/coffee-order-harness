# 커피 주문 핵심 기능 — Design

## 개요

시스템은 메뉴 목록 조회, 포인트 충전, 포인트 기반 주문·결제, 최근 7일 인기 메뉴 조회를 제공한다. 주문 데이터는 트랜잭셔널 아웃박스에 함께 저장한 뒤 별도 게시자가 외부 수집 플랫폼으로 전달한다.

## 인터페이스

- `GET /api/v1/menus`: 활성 메뉴의 ID, 이름, 가격 목록을 반환한다.
- `POST /api/v1/points/charges`: 사용자 식별값과 양수 금액을 받아 포인트를 충전한다.
- `POST /api/v1/orders`: 사용자 식별값과 메뉴 ID를 받아 포인트를 차감하고 주문을 확정한다.
- `GET /api/v1/orders/popular-menus`: 최근 7일 결제 완료 주문을 기준으로 상위 메뉴 3개를 반환한다.
- `OrderEventPublisher`: 이벤트 UUID, 이벤트 종류, JSON payload를 외부 수집 플랫폼에 전달하는 교체 가능한 포트다.

## 데이터 모델

- `menus`: 현재 판매 메뉴와 가격을 저장한다.
- `point_accounts`: 사용자별 현재 포인트 잔액을 저장한다.
- `point_ledgers`: 충전과 결제 금액, 연결 주문, 발생 시각을 변경 불가능한 이력으로 저장한다.
- `coffee_orders`: 주문 당시 메뉴 정보, 결제 금액, 상태와 주문 시각을 저장한다.
- `outbox_events`: 주문 이벤트 payload, 처리 상태, 재시도 횟수와 다음 시도 시각을 저장한다.

## 규칙 / 검증

- 충전 금액은 양수이며 1원은 1포인트다.
- 포인트 계정은 최초 충전 시 생성한다. 사용자 식별값 기본 키와 충돌 무시 삽입으로 동시 생성을 처리한다.
- 결제는 잔액 조건이 포함된 원자적 갱신이 한 행을 변경한 경우에만 성공한다.
- 포인트 차감, 주문, 원장, 아웃박스는 하나의 트랜잭션으로 커밋하거나 함께 롤백한다.
- 인기 메뉴는 조회 시점부터 7일 전 이후의 `PAID` 주문만 집계한다.
- 인기 메뉴는 주문 수 내림차순, 동률이면 메뉴 ID 오름차순으로 최대 3개다.
- 아웃박스 게시자는 처리 행을 비관적 잠금으로 선점하고 실패 시 지수 백오프로 재시도한다.
- 전송 이벤트 UUID는 외부 수신자가 중복 전송을 제거하는 멱등 키다.

## 관련 코드

- `src/main/java/com/example/coffeeorder/controller/`
- `src/main/java/com/example/coffeeorder/dto/`
- `src/main/java/com/example/coffeeorder/entity/`
- `src/main/java/com/example/coffeeorder/repository/`
- `src/main/java/com/example/coffeeorder/service/`
- `src/main/java/com/example/coffeeorder/event/`
- `src/main/java/com/example/coffeeorder/exception/`
- `src/test/java/com/example/coffeeorder/CoffeeOrderIntegrationTest.java`
- `src/test/java/com/example/coffeeorder/CoffeeOrderApiTest.java`
- `src/test/java/com/example/coffeeorder/OutboxEventTest.java`
