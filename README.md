# 커피 주문 시스템

여러 서버 인스턴스가 동시에 동작해도 포인트와 주문의 일관성을 유지하도록 설계한 Spring Boot REST API 프로젝트입니다.

## 기술 스택

- Java 17
- Spring Boot 3.5.3
- Spring Web, Validation, Data JPA
- H2(로컬·테스트), PostgreSQL(운영 권장)
- Gradle 9.5.1
- JUnit 5, Spring Boot Test

## 실행

```powershell
.\gradlew.bat bootRun
```

기본 주소는 `http://localhost:8080`입니다. 처음 실행하면 예시 메뉴 4개가 자동으로 생성됩니다.

```powershell
.\gradlew.bat test
.\gradlew.bat build
```

PostgreSQL을 사용할 때는 환경 변수를 지정합니다.

```powershell
$env:DB_URL='jdbc:postgresql://localhost:5432/coffee_order'
$env:DB_USERNAME='coffee'
$env:DB_PASSWORD='coffee'
$env:DDL_AUTO='validate'
.\gradlew.bat bootRun
```

## API 명세

### 메뉴 목록 조회

```http
GET /api/v1/menus
```

```json
[
  { "menuId": 1, "name": "Americano", "price": 4000 }
]
```

### 포인트 충전

```http
POST /api/v1/points/charges
Content-Type: application/json
```

```json
{
  "userId": "user-1",
  "amount": 10000
}
```

```json
{
  "userId": "user-1",
  "balance": 10000
}
```

충전 금액은 양수여야 하며 1원은 1포인트입니다. 계정이 없으면 충전 시 자동 생성합니다.

### 주문 및 결제

```http
POST /api/v1/orders
Content-Type: application/json
```

```json
{
  "userId": "user-1",
  "menuId": 1
}
```

```json
{
  "orderId": "b4d18f54-e49d-451b-b3db-a1d33e25bf5f",
  "userId": "user-1",
  "menuId": 1,
  "menuName": "Americano",
  "paymentAmount": 4000,
  "remainingBalance": 6000,
  "orderedAt": "2026-07-14T03:00:00Z"
}
```

### 최근 7일 인기 메뉴

```http
GET /api/v1/orders/popular-menus
```

```json
[
  { "menuId": 2, "name": "Cafe Latte", "orderCount": 12 },
  { "menuId": 1, "name": "Americano", "orderCount": 9 },
  { "menuId": 4, "name": "Cold Brew", "orderCount": 7 }
]
```

결제가 완료된 주문을 최근 7일 범위로 집계하고 주문 수 내림차순으로 최대 3개를 반환합니다. 주문 수가 같으면 메뉴 ID가 작은 순서입니다.

### 오류 응답

```json
{
  "timestamp": "2026-07-14T03:00:00Z",
  "status": 409,
  "code": "INSUFFICIENT_BALANCE",
  "message": "Point balance is insufficient",
  "path": "/api/v1/orders",
  "violations": []
}
```

| 상태 | 코드 | 조건 |
|---|---|---|
| 400 | `INVALID_REQUEST` | 필수값 누락, 빈 사용자 식별값, 0 이하 금액·메뉴 ID |
| 404 | `RESOURCE_NOT_FOUND` | 메뉴 또는 포인트 계정 없음 |
| 409 | `INSUFFICIENT_BALANCE` | 결제 포인트 부족 |

## ERD

```mermaid
erDiagram
    MENUS {
        bigint id PK
        varchar name
        bigint price
        boolean active
    }
    POINT_ACCOUNTS {
        varchar user_id PK
        bigint balance
    }
    POINT_LEDGERS {
        uuid id PK
        varchar user_id
        bigint amount
        varchar type
        uuid order_id
        timestamp created_at
    }
    COFFEE_ORDERS {
        uuid id PK
        varchar user_id
        bigint menu_id
        varchar menu_name
        bigint payment_amount
        varchar status
        timestamp ordered_at
    }
    OUTBOX_EVENTS {
        uuid id PK
        uuid aggregate_id
        varchar event_type
        text payload
        varchar status
        int attempts
        timestamp next_attempt_at
        timestamp created_at
        timestamp processed_at
    }

    MENUS ||--o{ COFFEE_ORDERS : ordered_as
    POINT_ACCOUNTS ||--o{ POINT_LEDGERS : records
    COFFEE_ORDERS ||--o| POINT_LEDGERS : payment
    COFFEE_ORDERS ||--|| OUTBOX_EVENTS : emits
```

주문에는 주문 당시 메뉴 이름과 가격을 저장합니다. 이후 메뉴가 변경되어도 결제 기록과 인기 메뉴 결과가 과거 사실을 유지하기 위해서입니다.

## 문제 해결 전략과 설계 의도

### 포인트 동시성

결제는 다음 조건부 갱신 한 번으로 처리합니다.

```sql
UPDATE point_accounts
SET balance = balance - :amount
WHERE user_id = :userId
  AND balance >= :amount
```

영향받은 행이 한 개일 때만 결제가 성공합니다. JVM 내부 잠금은 다른 서버 인스턴스와 공유되지 않으므로 사용하지 않았습니다. 데이터베이스의 행 잠금과 원자성을 이용하면 여러 인스턴스가 같은 사용자의 주문을 동시에 처리해도 잔액이 음수가 되지 않습니다.

충전도 원자 증가 연산을 사용합니다. 최초 계정 생성은 사용자 식별값의 기본 키와 `ON CONFLICT DO NOTHING`으로 여러 서버의 동시 생성 요청을 멱등하게 처리합니다.

### 트랜잭션 일관성

포인트 차감, 주문 저장, 포인트 원장 저장, 아웃박스 이벤트 저장은 하나의 데이터베이스 트랜잭션입니다. 어느 하나라도 실패하면 모두 롤백되므로 결제만 되고 주문이 없거나, 주문은 있는데 외부 전송 대상이 누락되는 상태를 방지합니다.

### 외부 데이터 전송

외부 API를 주문 트랜잭션에서 직접 호출하면 네트워크 실패와 DB 커밋 결과를 원자적으로 맞출 수 없습니다. 따라서 주문 트랜잭션은 아웃박스에 이벤트를 저장하고 별도 스케줄러가 전송합니다.

- 처리 대상 행을 비관적 잠금으로 선점해 여러 인스턴스의 동시 처리를 제한합니다.
- 실패 이벤트는 지수 백오프로 재시도합니다.
- 이벤트 UUID를 외부 플랫폼의 멱등 키로 전달합니다.
- 전송 성공 직후 프로세스가 종료되면 재전송될 수 있으므로, 실제 수신 플랫폼도 이벤트 UUID 기준 중복 제거가 필요합니다.
- 현재 `LoggingOrderEventPublisher`는 Mock 구현이며 실제 어댑터로 교체할 수 있습니다.

### 인기 메뉴

별도 캐시 카운터 대신 결제 완료 주문을 원천 데이터로 집계합니다. 요구사항 규모에서 정확성을 우선한 선택입니다. 트래픽이 증가하면 동일 API 계약을 유지하면서 집계 테이블 또는 스트림 기반 읽기 모델로 확장할 수 있습니다.

### 테스트 전략

- 포인트 충전과 주문·원장·아웃박스 저장 검증
- 잔액 부족 시 전체 롤백 검증
- 동일 잔액에 대한 8개 동시 주문 중 한 건만 성공하는지 검증
- 최근 7일 인기 메뉴 상위 3개와 정렬 검증
- 메뉴 API와 입력 검증 오류 형식 검증

## 주요 패키지

```text
com.example.coffeeorder
├── controller       HTTP 요청과 응답 처리
├── dto
│   ├── error        공통 오류 응답
│   ├── menu         메뉴 응답
│   ├── order        주문 요청·응답
│   └── point        포인트 요청·응답
├── entity           JPA 엔티티
├── event            외부 이벤트 발행 포트와 구현
├── exception        비즈니스 예외와 전역 예외 처리
├── repository       데이터 접근
└── service          유스케이스와 트랜잭션 경계
```

컨트롤러는 저장소를 직접 호출하지 않고 서비스에 유스케이스를 위임합니다. API DTO와 영속 엔티티는 서로 다른 패키지에 두어 외부 계약과 내부 저장 모델의 결합을 줄였습니다.
