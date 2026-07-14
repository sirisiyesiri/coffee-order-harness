# 계층별 패키지 구조 — Design

## 개요

애플리케이션 진입점을 제외한 운영 코드는 책임에 따라 계층별 패키지에 위치한다. 컨트롤러는 HTTP 경계를, 서비스는 유스케이스와 트랜잭션을, 저장소는 데이터 접근을 담당한다.

## 인터페이스

- `controller`: HTTP 요청을 검증하고 서비스 결과를 응답한다.
- `dto`: 기능별 요청·응답 계약을 정의한다.
- `service`: 비즈니스 유스케이스와 트랜잭션 경계를 제공한다.
- `repository`: 엔티티 영속성과 조회 계약을 제공한다.
- `event`: 외부 주문 이벤트 발행 포트와 구현을 제공한다.
- `exception`: 비즈니스 예외와 API 오류 변환을 담당한다.

## 데이터 모델

JPA 엔티티는 모두 `entity` 패키지에 위치하며 API DTO와 분리한다. 패키지 구조 변경은 테이블명, 열, 관계와 저장 데이터 계약을 변경하지 않는다.

## 규칙 / 검증

- 컨트롤러는 저장소를 직접 호출하지 않고 서비스를 호출한다.
- API 요청과 응답은 컨트롤러의 중첩 타입이 아닌 `dto`의 독립 파일로 정의한다.
- 애플리케이션 진입점은 컴포넌트 스캔을 위해 `com.example.coffeeorder` 최상위에 둔다.
- 계층 이동 시 외부 API 계약과 비즈니스 동작을 유지한다.

## 관련 코드

- `src/main/java/com/example/coffeeorder/controller/`
- `src/main/java/com/example/coffeeorder/dto/`
- `src/main/java/com/example/coffeeorder/entity/`
- `src/main/java/com/example/coffeeorder/event/`
- `src/main/java/com/example/coffeeorder/exception/`
- `src/main/java/com/example/coffeeorder/repository/`
- `src/main/java/com/example/coffeeorder/service/`
