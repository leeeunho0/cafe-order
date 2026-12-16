# ☕ 카페 주문 시스템 (CafeOrder)

카페 메뉴 조회·주문·취소와 직원용 주문 관리를 제공하는 **Spring Boot REST API** 입니다.
면접에서 자주 묻는 개념(트랜잭션 롤백, DI, 연관관계, 예외 처리, 인증/인가)을 **직접 동작하는 기능**으로 구현했습니다.

## 기술 스택

| 구분 | 사용 기술 |
|------|-----------|
| 언어 / 프레임워크 | Java 21, Spring Boot 4.0.x |
| 웹 | Spring Web (REST API) |
| 데이터 | Spring Data JPA, MySQL 8 |
| 보안 | Spring Security (BCrypt 비밀번호 암호화만 사용), HttpSession 로그인 |
| 기타 | Lombok, Gradle |

## 실행 방법

1. MySQL에 데이터베이스 생성: `CREATE DATABASE cafe_db;`
2. DB 비밀번호를 환경변수 `DB_PASSWORD`로 설정 (코드·GitHub에 비밀번호를 남기지 않기 위함)
3. 프로젝트 폴더에서 실행

```
gradlew bootRun
```

4. 서버가 뜨면 `http://localhost:8080` 에서 사용합니다.
   서버 시작 시 직원 계정(`staff`)이 자동 생성됩니다. (`DataInitializer`)

## 프로젝트 구조

```
com.yonsai.cafeorder
 ├─ config        SecurityConfig, DataInitializer
 ├─ exception     BusinessException, ErrorResponse, GlobalExceptionHandler
 ├─ menu          Menu, MenuRepository, MenuService, MenuController, DTO
 ├─ member        Member, MemberRepository, MemberService, MemberController, LoginCheck, DTO
 ├─ discount      DiscountPolicy, RateDiscountPolicy, FixDiscountPolicy
 └─ order         Order, OrderItem, OrderRepository, OrderItemRepository,
                  OrderService, OrderController, DTO
```

요청은 `Controller → Service → Repository → DB` 순서로 흐르고, 계층별 역할은 다음과 같습니다.

- **Controller**: 요청 받기, 로그인·권한 확인, 응답 반환
- **Service**: 업무 규칙 검사, 트랜잭션 처리
- **Repository**: DB 조회·저장 (Spring Data JPA)

## ERD

```mermaid
erDiagram
    MEMBER ||--o{ ORDERS : "주문한다"
    ORDERS ||--|{ ORDER_ITEM : "포함한다"
    MENU   ||--o{ ORDER_ITEM : "담긴다"

    MEMBER {
        bigint id PK
        varchar username UK "로그인 아이디"
        varchar password "BCrypt 암호화"
        varchar name
        varchar role "USER 또는 STAFF"
    }
    MENU {
        bigint id PK
        varchar name
        int price
        int stock "재고"
        bit available "판매 여부"
    }
    ORDERS {
        bigint id PK
        bigint member_id FK
        varchar status "ORDERED / PREPARING / COMPLETED / CANCELED"
        int total_price
        int discount_amount
        int final_price
        datetime created_at
    }
    ORDER_ITEM {
        bigint id PK
        bigint order_id FK
        bigint menu_id FK
        int quantity
        int price "주문 당시 가격(스냅샷)"
    }
```

- 주문 테이블 이름은 `orders` 입니다. `order`는 SQL 예약어라 `@Table(name = "orders")`로 지정했습니다.
- `order_item.price`는 **주문 당시 가격**을 저장합니다. 메뉴 가격이 나중에 바뀌어도 과거 주문 금액이 변하지 않습니다.

## API 명세

### 메뉴

| 메서드 | URL | 설명 | 권한 | 주요 응답 |
|--------|-----|------|------|-----------|
| GET | `/menus` | 판매 중인 메뉴 목록 | 누구나 | 200 |
| POST | `/staff/menus` | 메뉴 등록 | 직원 | 201 / 400 / 401 / 403 |
| PUT | `/staff/menus/{id}` | 메뉴 수정 | 직원 | 200 / 400 / 401 / 403 / 404 |

### 회원

| 메서드 | URL | 설명 | 주요 응답 |
|--------|-----|------|-----------|
| POST | `/members/signup` | 회원가입 (비밀번호 BCrypt 저장) | 201 / 400 / 409(아이디 중복) |
| POST | `/members/login` | 로그인 (세션 생성) | 200 / 401 |
| POST | `/members/logout` | 로그아웃 | 204 |
| GET | `/members/me` | 내 정보 | 200 / 401 |

### 주문

| 메서드 | URL | 설명 | 권한 | 주요 응답 |
|--------|-----|------|------|-----------|
| POST | `/orders` | 주문하기 (재고 차감, 할인 적용) | 로그인 | 201 / 400 / 401 / 404 / 409(재고 부족) |
| GET | `/orders` | 내 주문 목록 (최신순) | 로그인 | 200 / 401 |
| GET | `/orders/{id}` | 내 주문 상세 | 본인 | 200 / 401 / 403 / 404 |
| PUT | `/orders/{id}/cancel` | 주문 취소 + 재고 복구 | 본인, 접수 상태만 | 200 / 401 / 403 / 404 / 409 |
| GET | `/staff/orders` | 전체 주문 목록 (최신순) | 직원 | 200 / 401 / 403 |
| PUT | `/staff/orders/{id}/status` | 주문 상태 변경 | 직원 | 200 / 400 / 401 / 403 / 404 / 409 |

### 공통 에러 응답

모든 예외는 `GlobalExceptionHandler`에서 한 곳에서 처리해 같은 모양의 JSON으로 응답합니다.

```json
{ "status": 409, "message": "접수 상태의 주문만 취소할 수 있습니다. (현재: PREPARING)" }
```

| 코드 | 의미 | 예 |
|------|------|----|
| 400 | 요청 값이 잘못됨 | 빈 주문, 수량 0, 지정할 수 없는 상태 값 |
| 401 | 로그인 필요 | 로그인 없이 주문 |
| 403 | 권한 없음 | 남의 주문 조회·취소, 손님이 직원 API 호출 |
| 404 | 대상 없음 | 없는 메뉴·주문 |
| 409 | 현재 상태와 충돌 | 재고 부족, 이미 취소된 주문 취소 |

## 주문 상태 흐름

```
ORDERED(접수) ──직원──▶ PREPARING(제조 중) ──직원──▶ COMPLETED(완료)
     │
     └──회원 취소(접수 상태만)──▶ CANCELED(취소, 재고 복구)
```

- 허용된 흐름만 `canChange(from, to)` 한 메서드에 모았습니다. 규칙이 바뀌면 이 메서드만 고치면 됩니다.
- 직원은 `CANCELED`를 직접 지정할 수 없습니다. 취소는 재고 복구가 함께 일어나야 해서 회원 취소 API 한 곳으로만 처리합니다.

## 핵심 설계 포인트

### 1. 트랜잭션과 롤백

주문은 "주문 저장 → 항목 저장 → 재고 차감"이 한 묶음입니다. `@Transactional`로 묶어서 중간에 예외가 나면 **전부 되돌아갑니다.**
재고가 부족한 메뉴를 섞어 주문하면 409가 나고, 앞 메뉴의 재고도 줄지 않는 것을 테스트로 확인했습니다.
주문 취소도 같은 방식으로 "재고 복구 + 상태 변경"이 함께 성공하거나 함께 실패합니다.

### 2. 의존성 주입(DI)과 할인 정책 교체

`DiscountPolicy` interface를 만들고 `RateDiscountPolicy`(10% 할인)와 `FixDiscountPolicy`(고정 1,000원 할인)를 구현했습니다.
`@Primary`를 붙인 쪽이 주입되므로 **`OrderService`를 수정하지 않고** 할인 방식을 바꿀 수 있습니다.
(1만 원 이상 주문부터 할인 적용)

### 3. 연관관계와 지연 로딩

`Order → Member`, `OrderItem → Order`, `OrderItem → Menu`는 `@ManyToOne(fetch = FetchType.LAZY)`와 `@JoinColumn`으로 연결했습니다.
`Order`가 항목 리스트를 들고 있지 않고, 필요할 때 `OrderItemRepository.findByOrderId`로 조회하는 단순한 구조입니다.

### 4. 인증 · 인가

- 로그인은 `HttpSession`으로 유지하고, `LoginCheck`로 **로그인 안 함 → 401**, **직원 아님 → 403** 을 구분합니다.
- 비밀번호는 `BCrypt`로 암호화해 저장합니다. Spring Security는 암호화만 사용하고 요청은 모두 허용(`permitAll`)한 뒤, 접근 제어는 직접 만든 `LoginCheck`로 처리합니다.
- 본인 확인: 주문 조회·취소는 주문의 회원 id와 세션의 회원 id를 비교해 다르면 403으로 막습니다.

### 5. 예외 처리

`BusinessException(HttpStatus, message)`을 던지면 `@RestControllerAdvice`의 `GlobalExceptionHandler`가 `ErrorResponse`로 바꿔 응답합니다.
Controller·Service에 `try-catch`가 흩어지지 않습니다.

### 6. 그 외

- DB 비밀번호는 환경변수로 읽어 코드와 GitHub에 남기지 않았습니다.
- DTO는 `record`로 만들어 Entity를 그대로 노출하지 않습니다.
- 상태 값은 enum 대신 문자열 상수로 관리했습니다.

## 알려진 한계와 개선 과제

| 한계 | 개선 방향 |
|------|-----------|
| 주문 목록에서 주문마다 항목을 따로 조회해 주문이 많아질수록 쿼리가 늘어남 (N+1) | 항목을 한 번에 조회하는 쿼리로 변경 |
| 목록 조회에 페이징이 없음 | 페이징 적용 |
| 락이 없어 동시에 같은 재고를 주문하거나 같은 주문을 동시에 취소하면 재고가 어긋날 수 있음 | 낙관적/비관적 락 적용 |
| 서버를 재시작하면 세션이 사라져 다시 로그인해야 함 | 세션 저장소 분리 |
| 직원 주문 목록에 주문자 이름이 없음 | 응답에 주문자 정보 추가 |