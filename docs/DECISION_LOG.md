# 서울 공공 도서관 책 검색 서비스
## Decision Log (의사결정 기록)

**최종 갱신일:** 2026년 2월 2일 (TASK-006, 007, 008 완료)

---

이 문서는 프로젝트 진행 과정에서의 질의/요청 사항과 그에 대한 답변/조치 내용을 시간순으로 기록합니다.

---

## 1. 문서 분석 및 불일치 식별

**일시:** 2026-01-30
**요청:** docs/ 내의 PRD.md, TRD.md, TASKS.md 3개 문서를 읽고 완벽하게 분석

**답변 요약:**

각 문서의 역할과 핵심 내용을 정리하고, 문서 간 **5가지 불일치 사항**을 식별함.

| # | 불일치 항목 | 내용 |
|---|-----------|------|
| 1 | 백엔드 기술 스택 | TRD는 Node.js/Express 또는 Python/FastAPI, TASKS는 Spring Boot 3.2.x |
| 2 | DB 버전 | TRD는 PostgreSQL 14+, TASKS는 PostgreSQL 15 |
| 3 | 테스트 도구 | TRD는 Jest/Supertest(JS), TASKS는 JUnit 5/Mockito(Java) |
| 4 | 개발 일정 | PRD는 4-Phase 11주, TASKS는 9-Phase 15주 |
| 5 | 마이그레이션 도구 | TRD는 Knex.js(Node.js), TASKS는 Flyway(Java) |

추가로 TASKS에서 누락 가능한 항목 3가지도 지적함:
- 검색어 자동완성 데이터 구축
- 지도 길찾기 연동
- SMS/이메일 발송 인프라

---

## 2. 기술 스택 확정 및 문서 통일

**일시:** 2026-01-30
**요청:** 기술 스택을 명확히 하고 문서를 통일해 달라 (6가지 결정)

**결정 사항:**

| # | 결정 항목 | 확정 내용 |
|---|----------|----------|
| 1 | Backend 프레임워크 | **Spring Boot 3.2.x (Java 17+)** |
| 2 | 데이터베이스 | **PostgreSQL 14+** |
| 3 | 테스트 도구 | **JUnit 5, Mockito, MockMvc, TestContainers** |
| 4 | 프로젝트 일정 | **TASKS 기준 9-Phase 15주** |
| 5 | 누락 기능 추가 | **자동완성, 길찾기, SMS/이메일 태스크 추가** |
| 6 | 마이그레이션 도구 | **Flyway** |

**조치 내용:**

### PRD.md (1곳 수정)
- 개발 일정을 4-Phase 11주 → 9-Phase 15주로 갱신

### TRD.md (18곳 수정)
- 백엔드 기술 스택: Node.js/FastAPI → Spring Boot 3.2.x
- 인증: JWT → Spring Security + JWT
- 코드 예시 6곳: JavaScript → Java (WebClient, FCM, BCrypt, Cache, Logging)
- 테스트: Jest/Supertest → JUnit 5/MockMvc
- CI/CD: npm → Gradle
- Docker Compose: 포트 3000→8080, Spring 환경변수 방식
- 환경 설정: .env → application.yml (Flyway 설정 포함)
- 스크립트: package.json → Gradle 태스크
- 마이그레이션: Knex.js → Flyway SQL
- 참고 문서: Express/FastAPI 제거, Spring Boot/Security/Flyway 추가
- 용어: Flyway, JPA 항목 추가

### TASKS.md (5곳 수정)
- PostgreSQL 15 → 14+
- 신규 태스크 3개 추가 (TASK-080, 081, 082)
- 전체 태스크 수: 85 → 88개
- 예상 소요 기간: 112일 → 117일
- 우선순위별/역할별 집계 테이블 갱신

---

## 3. CLAUDE.md 생성

**일시:** 2026-01-30
**요청:** PRD, TRD, TASKS를 참고하여 CLAUDE.md 파일 생성

**조치 내용:**
- 프로젝트 루트에 `CLAUDE.md` 생성
- 포함 내용: 프로젝트 개요, 기술 스택, 아키텍처, 패키지 구조, 주요 명령어, DB 스키마 요약, API 엔드포인트 표, 외부 API 정리, 캐싱 전략, 코딩 컨벤션, 보안 체크리스트, 성능 목표, 프로젝트 일정, 참조 문서 링크

---

## 4. TASK-001: Backend 프로젝트 환경 구성

**일시:** 2026-01-30
**요청:** TASK-001부터 구현 시작

**결정 사항:**

| # | 결정 항목 | 확정 내용 |
|---|----------|----------|
| 1 | 프로젝트 구조 | **Monorepo** (`backend/`, `frontend/` 분리) |
| 2 | Gradle DSL | **Kotlin DSL** (`.kts`) |
| 3 | Spring Boot 버전 | **3.5.10** (Initializr에서 3.2.x 미제공으로 최신 안정 버전 사용) |
| 4 | Gradle 버전 | **8.14.4** (Wrapper 자동 설정) |
| 5 | JDK | **21** (로컬 환경 기준, 소스 호환성 17) |

**조치 내용:**
- Spring Initializr로 `backend/` 프로젝트 생성
- build.gradle.kts: JWT(jjwt), TestContainers 의존성 추가
- Clean Architecture 4개 패키지 생성 (domain, application, infrastructure, presentation)
- application.yml + application-local.yml 설정 파일 작성
- 프로젝트 루트 .gitignore 생성
- `./gradlew build -x test` 성공 확인

---

## 5. TASK-004: Frontend 프로젝트 초기 설정

**일시:** 2026-01-30
**요청:** TASK-004부터 진행 (TASK-002, 003 건너뜀)

**결정 사항:**

| # | 결정 항목 | 확정 내용 |
|---|----------|----------|
| 1 | UI 라이브러리 | **Tailwind CSS** (TASK-005에서 설치) |
| 2 | 상태관리 | **Zustand** (TASK-005에서 설치) |
| 3 | React 버전 | **19.2.0** (Vite 기본 생성) |
| 4 | Vite 버전 | **7.2.4** |
| 5 | TypeScript | **5.9.3** (`verbatimModuleSyntax`, `erasableSyntaxOnly` 활성) |
| 6 | react-router-dom | **7.13.0** |

**조치 내용:**
- Vite + React + TypeScript 프로젝트는 MINGW64 셸 호환 이슈로 사용자가 수동 생성
- vite.config.ts: `@/` 경로 별칭, API 프록시(`/api` → `localhost:8080`) 설정
- tsconfig.app.json: `@/*` → `src/*` 경로 매핑 추가
- index.html: `lang="ko"`, 제목 한글화
- React Router: `createBrowserRouter`로 7개 라우트 정의
- 7개 placeholder 페이지 생성 (Home, BookDetail, Libraries, LibraryDetail, Notifications, LoginPage, SignupPage)
- App.tsx: `RouterProvider` 적용
- 디렉토리 구조 생성: `components/common/`, `services/`, `stores/`, `hooks/`, `types/`, `utils/` (.gitkeep)
- Vite 기본 파일 정리 (App.css, index.css 초기화, react.svg 삭제)
- `npx vite build` 성공 확인 (49 modules, 2.63s)
- Node.js 20.16.0 → 20.19+ 업그레이드 권장 경고 확인

---

## 6. TASK-002: 데이터베이스 환경 구성

**일시:** 2026-01-30
**요청:** TASK-002 수행

**조치 내용:**

### Docker Compose
- 프로젝트 루트에 `docker-compose.yml` 생성
- PostgreSQL 14 컨테이너 (`library-postgres`, port 5432, DB: `library_db`)
- Redis 7 컨테이너 (`library-redis`, port 6379)
- 둘 다 healthcheck 및 named volume 설정

### Flyway 마이그레이션
- `V1__init_schema.sql` 생성 (6개 테이블 + 6개 인덱스)

| 테이블 | 설명 | 비고 |
|--------|------|------|
| `users` | 사용자 계정 | email UNIQUE |
| `books` | 도서 메타데이터 | isbn UNIQUE |
| `libraries` | 도서관 정보 | 위도/경도 포함 |
| `library_books` | 소장/대여 정보 | FK(library, book), UNIQUE(library_id, book_id) |
| `notifications` | 알림 신청 | FK(user, book, library) |
| `search_history` | 검색 기록 | FK(user) |

### JPA Entity
- `domain/entity/` 패키지에 6개 Entity 클래스 생성
- Lombok (`@Getter`, `@NoArgsConstructor`, `@Builder`) 활용
- 모든 연관관계 `FetchType.LAZY` 적용
- `@PreUpdate`로 `updatedAt` 자동 갱신
- TRD 스키마에 `created_at`, `updated_at` 컬럼 보강 (감사 추적용)

### 빌드 검증
- `./gradlew build -x test` 성공 (테스트는 DB 미연결로 제외)

---

## 7. TASK-003: 캐싱 인프라 구성

**일시:** 2026-01-30
**요청:** TASK-003 수행

**조치 내용:**

### Spring Cache + Redis 설정
- `infrastructure/config/RedisCacheConfig.java` 생성
- `@EnableCaching` 활성화
- CacheManager 설정: RedisCacheManager with 개별 TTL
- RedisTemplate 설정: String Key + JSON Value (Jackson 직렬화)

**캐시 전략:**

| 캐시 이름 | TTL | 용도 |
|----------|-----|------|
| `bookSearch` | 1시간 | 도서 검색 결과 (TRD 8.2) |
| `libraryList` | 24시간 | 도서관 목록 정보 |
| `bookstorePrice` | 6시간 | 서점 가격 정보 |

### Jackson ObjectMapper 설정
- JavaTimeModule 등록 (LocalDateTime 등 Java 8 시간 타입 지원)
- `WRITE_DATES_AS_TIMESTAMPS` 비활성화 (ISO-8601 포맷)
- Null 값 캐싱 비활성화

### 테스트 코드
- `RedisCacheConfigTest.java`: Bean 생성 검증
- `RedisConnectionTest.java`: Redis 연결 및 데이터 저장/조회 테스트

### 문서화
- `backend/README.md` 생성: 로컬 개발 환경 설정, Docker 사용법, 주요 명령어, 트러블슈팅

### 빌드 검증
- `./gradlew build -x test` 성공
- Redis 연결 테스트는 사용자 수동 확인 필요 (`docker exec -it library-redis redis-cli ping`)

---

## 변경 이력 (Changelog)

| 일시 | 변경 대상     | 변경 내용                                                           |
|------|-----------|-----------------------------------------------------------------|
| 2026-01-30 | PRD.md    | 개발 일정 9-Phase 15주로 갱신                                           |
| 2026-01-30 | TRD.md    | 기술 스택 Spring Boot 기준 전면 갱신 (18곳)                                |
| 2026-01-30 | TASKS.md  | PostgreSQL 14+, 신규 태스크 3개, 집계 갱신                                |
| 2026-01-30 | CLAUDE.md | 신규 생성 (PRD/TRD/TASKS 기반 프로젝트 컨텍스트)                              |
| 2026-01-30 | backend/  | TASK-001 완료 - Spring Boot 3.5.10 프로젝트 생성, Clean Architecture 구조 |
| 2026-01-30 | frontend/ | TASK-004 완료 - React + Vite 초기 설정 및 라우팅/구조 구성              |
| 2026-01-30 | backend/  | TASK-002 완료 - Docker Compose(PostgreSQL/Redis), Flyway 스키마/Entity 추가 |
| 2026-01-30 | backend/  | TASK-003 완료 - Redis 캐시 설정, CacheManager/RedisTemplate 구성 |
| 2026-01-30 | backend/  | backend/README.md 생성 - 로컬 개발 환경 설정 가이드 |

---

## 8. TASK-005: Frontend UI 및 상태관리 설정

**일시:** 2026-02-02
**요청:** TASK-005 수행

**조치 내용:**

### 1. Tailwind CSS 설치 및 설정
- `tailwind.config.js` 생성: content 경로, primary 컬러 팔레트 정의
- `postcss.config.js` 생성: Tailwind + Autoprefixer 플러그인
- `src/index.css` 업데이트: Tailwind directives, 커스텀 컴포넌트 클래스 (btn-primary, btn-secondary, card, input-field)

**Tailwind 버전:** 3.4.17

### 2. Zustand 상태관리 설정
- `stores/authStore.ts`: 사용자 인증 상태 (user, JWT 토큰), persist 미들웨어
- `stores/searchStore.ts`: 검색 기록 최대 10개, 중복 제거, persist
- `stores/uiStore.ts`: 전역 로딩, Toast 메시지, 모바일 메뉴
- `stores/index.ts`: 통합 export

**Zustand 버전:** 5.0.3

### 3. Axios 인스턴스 설정
- `services/api.ts`:
  - baseURL: `/api` (Vite 프록시)
  - Request 인터셉터: JWT 토큰 자동 헤더 추가, 요청 로깅
  - Response 인터셉터: 401 Unauthorized → 토큰 자동 갱신 시도, 에러 메시지 추출

**Axios 버전:** 1.7.9

### 4. API 서비스 레이어 구성
- `services/authService.ts`: 로그인, 회원가입, 토큰 갱신
- `services/bookService.ts`: 검색, 자동완성, 상세, 도서관 소장 정보, 서점 정보
- `services/libraryService.ts`: 도서관 목록, 상세
- `services/notificationService.ts`: 알림 신청, 조회, 취소
- `services/index.ts`: 통합 export

### 5. TypeScript 타입 정의
- `types/user.ts`: User, LoginRequest, LoginResponse, SignupRequest
- `types/book.ts`: Book, SearchType, BookSearchParams, LibraryBook, BookstoreInfo
- `types/library.ts`: Library, LibrarySearchParams
- `types/notification.ts`: Notification, NotificationCreateRequest

### 6. 문서화
- `frontend/README.md` 업데이트: 기술 스택, 프로젝트 구조, 주요 기능, 개발 환경 설정, Vite/Tailwind 커스터마이징 가이드

### 빌드 검증
- `npm run build` 성공 확인

---

## 9. TASK-006: Book 엔티티 - Value Object 구현

**일시:** 2026-02-02
**요청:** TASK-006 수행 (Book 엔티티에 Value Object 적용)

**배경:**

- TASK-002에서 기본 JPA Entity 생성 완료
- TASK-006~011은 도메인 엔티티에 Value Object 패턴 적용 요구
- Clean Architecture 및 DDD 원칙 준수 목적

**조치 내용:**

### 1. Value Object 패키지 생성

`backend/src/main/java/com/library/domain/vo/` 패키지 생성

### 2. Value Object 구현 (4개)

#### ISBN.java

- ISBN-10 (10자리) 또는 ISBN-13 (13자리) 유효성 검증
- 하이픈 제거 정규화
- `@Embeddable` 적용
- 불변 객체 (팩토리 메서드 `of()`)
- 비즈니스 메서드: `isIsbn13()`, `isIsbn10()`, `toFormattedString()`

#### Title.java

- 필수값 검증
- 최대 500자 제한
- 불변 객체
- 비즈니스 메서드: `contains()`, `startsWith()`

#### Author.java

- 선택값 (null 허용)
- 최대 200자 제한
- 불변 객체
- 비즈니스 메서드: `isPresent()`, `contains()`

#### Publisher.java

- 선택값 (null 허용)
- 최대 200자 제한
- 불변 객체
- 비즈니스 메서드: `isPresent()`, `contains()`

### 3. Book 엔티티 리팩토링

**변경 전:**

```java

@Column(length = 13, unique = true)
private String isbn;

@Column(length = 500, nullable = false)
private String title;

private String author;
private String publisher;
```

**변경 후:**

```java

@Embedded
private ISBN isbn;

@Embedded
private Title title;

@Embedded
private Author author;

@Embedded
private Publisher publisher;
```

**추가 개선사항:**

- 팩토리 메서드 패턴 적용: `Book.create()`
- 비즈니스 로직 메서드 추가:
  - `titleContains()`, `authorContains()`, `publisherContains()`
  - `isPublishedIn(int year)`, `isNewRelease()` (1년 이내 신간 판단)
- `update()` 메서드: 도서 정보 수정 (VO 유효성 검증 자동)
- `category` 필드 추가 (도서 분류용)
- 인덱스 추가: `@Index(name = "idx_book_title")`, `@Index(name = "idx_book_author")`

### 4. 장점

**타입 안전성:**

- 컴파일 타임에 타입 체크
- ISBN은 ISBN 타입으로만 표현

**유효성 검증:**

- Value Object 생성 시점에 검증
- 잘못된 값은 객체 생성 불가 (불변성 보장)

**도메인 로직 캡슐화:**

- ISBN 포맷팅, 제목 검색 등 비즈니스 로직이 VO에 위치
- 엔티티 코드 간결화

**재사용성:**

- ISBN, Title 등은 다른 도메인에서도 재사용 가능

### 빌드 검증

- `./gradlew build -x test` 성공

---

## 10. TASK-007: Library 엔티티 - Value Object 구현

**일시:** 2026-02-02
**요청:** TASK-007 수행 (Library 엔티티에 Value Object 적용)

**조치 내용:**

### 1. Value Object 구현 (3개)

#### Location.java

- 위도(Latitude), 경도(Longitude) 묶음
- 유효 범위 검증: 위도 -90~90, 경도 -180~180
- `@Embeddable` 적용, 불변 객체
- **비즈니스 메서드:**
  - `distanceFrom(Location other)`: Haversine 공식으로 거리 계산 (km)
  - `isWithinRadius(Location other, double radiusKm)`: 반경 내 포함 여부
  - `isPresent()`: 위치 정보 존재 확인

#### Address.java

- 주소 정보 (선택값, 최대 500자)
- 불변 객체
- **비즈니스 메서드:**
  - `contains(keyword)`: 키워드 포함 여부
  - `isInDistrict(district)`: 특정 구 포함 여부
  - `isRoadAddress()`: 도로명 주소 여부

#### OperatingHours.java

- 운영 시간 정보 (선택값, 최대 500자)
- 불변 객체
- **비즈니스 메서드:**
  - `isOpenOn(DayOfWeek)`: 특정 요일 운영 여부
  - `isOpenNow()`: 현재 운영 중 여부
  - `is24Hours()`: 24시간 운영 여부

### 2. Library 엔티티 리팩토링

**변경 전:**

```java
private String address;
private BigDecimal latitude;
private BigDecimal longitude;
private String operatingHours;
```

**변경 후:**

```java

@Embedded
private Address address;
@Embedded
private Location location;
@Embedded
private OperatingHours operatingHours;
```

**추가 개선사항:**

- 팩토리 메서드: `Library.create()`
- 비즈니스 로직 메서드:
  - `distanceFrom(Library other)`, `distanceFromLocation(lat, lng)`
  - `isWithinRadius(lat, lng, radiusKm)`: 반경 필터링
  - `isInDistrict(district)`: 구 필터링
  - `isOpenNow()`, `is24Hours()`: 운영 상태 확인
- 필드 추가: `district`, `website`, `closedDays`
- 인덱스 추가: `idx_library_name`, `idx_library_location`

### 3. 핵심 기능: Haversine 거리 계산

**Location VO의 거리 계산 공식:**

```java
// 지구 곡률을 고려한 정확한 거리 (km)
final int EARTH_RADIUS_KM = 6371;
double a = sin(dLat / 2)² +

cos(lat1) ×

cos(lat2) ×

sin(dLon/2)²
double c = 2 ×

atan2(√a, √(1-a))
distance =EARTH_RADIUS_KM ×c
```

**사용 예:**

```java
Library gangnam = Library.create("강남도서관",
        BigDecimal.valueOf(37.5172), BigDecimal.valueOf(127.0473));
Library seocho = Library.create("서초도서관",
        BigDecimal.valueOf(37.4838), BigDecimal.valueOf(127.0324));

double distance = gangnam.distanceFrom(seocho);  // ~3.8 km
boolean isNearby = gangnam.isWithinRadius(
        BigDecimal.valueOf(37.5), BigDecimal.valueOf(127.0), 5.0);  // true
```

### 4. 장점

**도메인 로직 캡슐화:**

- 거리 계산 로직이 Location VO에 위치 → Service 레이어 간결화

**재사용성:**

- Location VO는 User의 현재 위치 등 다른 엔티티에서도 재사용 가능

**비즈니스 규칙 명확화:**

- "반경 5km 이내 도서관" → `isWithinRadius()` 메서드로 명확히 표현

### 빌드 검증
- `./gradlew build -x test` 성공

---

## 11. TASK-008: LibraryBook 엔티티 - 대여 상태 관리 및 연관관계

**일시:** 2026-02-02
**요청:** TASK-008 수행 (LibraryBook 엔티티 개선 - 대여 상태 관리)

**조치 내용:**

### 1. LoanStatus Enum 생성

도서 대여 상태를 타입 안전하게 관리하기 위한 Enum:

```java
public enum LoanStatus {
  AVAILABLE("대여 가능"),
  ON_LOAN("대여 중"),
  RESERVED("예약됨");
}
```

**비즈니스 메서드:**

- `isAvailable()`: 대여 가능 상태 확인
- `isOnLoan()`: 대여 중 상태 확인
- `isReserved()`: 예약 상태 확인

### 2. LibraryBook 엔티티 리팩토링

**변경 전:**

```java

@Column(length = 20, nullable = false)
private String status = "available";

@Column(name = "due_date")
private LocalDate dueDate;
```

**변경 후:**

```java
@Enumerated(EnumType.STRING)
@Column(name = "status", length = 20, nullable = false)
private LoanStatus status;

@Column(name = "total_copies", nullable = false)
private Integer totalCopies;

@Column(name = "available_copies", nullable = false)
private Integer availableCopies;

@Column(name = "due_date")
private LocalDate dueDate;
```

**추가 필드:**

- `totalCopies`: 총 소장 부수
- `availableCopies`: 대여 가능 부수
- `createdAt`: 생성일

### 3. 비즈니스 로직 메서드

**대여 관리:**

- `loan(LocalDate dueDate)`: 대여 처리
- `returnBook()`: 반납 처리
- `reserve()`: 예약 처리
- `cancelReservation()`: 예약 취소

**상태 확인:**

- `isLoanable()`: 대여 가능 여부 (상태=AVAILABLE && availableCopies > 0)
- `isOverdue()`: 반납일 지났는지 확인
- `isDueSoon()`: 반납일 임박 (D-3 이내)
- `getLoanRate()`: 대여율 계산 (%)

**기타:**

- `updateCopies(total, available)`: 소장 부수 업데이트
- `belongsTo(library, book)`: 특정 도서관/도서 여부 확인

### 4. 사용 예제

```java
// 도서관에 도서 등록 (총 3부 소장)
LibraryBook lb = LibraryBook.create(library, book, 3);
// 초기 상태: AVAILABLE, available=3, total=3

// 대여 처리
lb.loan(LocalDate.now().plusDays(14));
// 상태: AVAILABLE, available=2, total=3

// 추가 대여
lb.loan(LocalDate.now().plusDays(14));
lb.loan(LocalDate.now().plusDays(14));
// 상태: ON_LOAN, available=0, total=3 (모두 대여 중)

// 대여 불가능 상태에서 대여 시도
lb.loan(LocalDate.now().plusDays(14));
// IllegalStateException 발생

// 반납 처리
lb.returnBook();
// 상태: AVAILABLE, available=1, total=3

// 대여율 확인
double rate = lb.getLoanRate();  // 66.67% (2/3)
```

### 5. Flyway 마이그레이션

`V2__add_library_book_copies.sql` 생성:

- `total_copies`, `available_copies` 컬럼 추가
- `created_at` 컬럼 추가
- `status` VARCHAR(20)로 변경, enum 값으로 업데이트
- 인덱스 추가: `idx_library_book_status`, `idx_library_book_library`, `idx_library_book_book`
- 제약조건 추가: `available_copies <= total_copies`

### 6. 장점

**타입 안전성:**

- String → LoanStatus enum으로 변경
- 컴파일 타임에 타입 체크

**비즈니스 규칙 명확화:**

- 대여/반납 로직이 엔티티에 캡슐화
- Service 레이어 간결화

**데이터 무결성:**

- `available_copies <= total_copies` 제약조건
- 상태 전이 로직 (AVAILABLE ↔ ON_LOAN ↔ RESERVED)

### 빌드 검증

- `./gradlew build -x test` 성공

---

## 변경 이력 (Changelog)

| 일시         | 변경 대상     | 변경 내용                                                                         |
|------------|-----------|-------------------------------------------------------------------------------|
| 2026-01-30 | PRD.md    | 개발 일정 9-Phase 15주로 갱신                                                         |
| 2026-01-30 | TRD.md    | 기술 스택 Spring Boot 기준 전면 갱신 (18곳)                                              |
| 2026-01-30 | TASKS.md  | PostgreSQL 14+, 신규 태스크 3개, 집계 갱신                                              |
| 2026-01-30 | CLAUDE.md | 신규 생성 (PRD/TRD/TASKS 기반 프로젝트 컨텍스트)                                            |
| 2026-01-30 | backend/  | TASK-001 완료 - Spring Boot 3.5.10 프로젝트 생성, Clean Architecture 구조               |
| 2026-01-30 | frontend/ | TASK-004 완료 - React + Vite 초기 설정 및 라우팅/구조 구성                                  |
| 2026-01-30 | backend/  | TASK-002 완료 - Docker Compose(PostgreSQL/Redis), Flyway 스키마/Entity 추가          |
| 2026-01-30 | backend/  | TASK-003 완료 - Redis 캐시 설정, CacheManager/RedisTemplate 구성                      |
| 2026-01-30 | backend/  | backend/README.md 생성 - 로컬 개발 환경 설정 가이드                                        |
| 2026-02-02 | frontend/ | TASK-005 완료 - Tailwind CSS, Zustand, Axios 설정 및 API 서비스 레이어 구성                |
| 2026-02-02 | frontend/ | frontend/README.md 업데이트 - 기술 스택 및 프로젝트 구조 문서화                                 |
| 2026-02-02 | docs/     | LOCAL_SETUP.md, README.md, 실행 스크립트 생성 - 로컬 실행 가이드                             |
| 2026-02-02 | backend/  | TASK-006 완료 - Book 엔티티 Value Object 적용 (ISBN, Title, Author, Publisher)       |
| 2026-02-02 | backend/  | domain/vo 패키지 생성 - DDD Value Object 패턴 적용 시작                                  |
| 2026-02-02 | backend/  | TASK-007 완료 - Library 엔티티 Value Object 적용 (Location, Address, OperatingHours) |
| 2026-02-02 | backend/  | Location VO - Haversine 공식 거리 계산 구현                                           |
| 2026-02-02 | backend/  | TASK-008 완료 - LibraryBook 엔티티 대여 상태 관리 (LoanStatus enum)                      |
| 2026-02-02 | backend/  | Flyway V2 마이그레이션 - library_books 테이블 소장 부수 필드 추가                              |

---

**문서 끝**
