# Seoul Library Search Backend

서울 공공 도서관 책 검색 서비스 Backend API

## 기술 스택

- **Framework:** Spring Boot 3.5.10
- **Language:** Java 17+
- **Build Tool:** Gradle 8.14.4 (Kotlin DSL)
- **Database:** PostgreSQL 14+
- **Cache:** Redis 7+
- **ORM:** Spring Data JPA (Hibernate)
- **Migration:** Flyway
- **Security:** Spring Security + JWT
- **Test:** JUnit 5, Mockito, TestContainers

## 프로젝트 구조 (Clean Architecture)

```
src/main/java/com/library/
├── domain/          # 도메인 모델 (Entity, VO, Repository 인터페이스)
│   └── entity/      # JPA Entity 클래스
├── application/     # 비즈니스 로직 (Service, UseCase, DTO)
├── infrastructure/  # 외부 시스템 연동 (JPA 구현, 외부 API, Config)
│   └── config/      # Spring Configuration
└── presentation/    # API 엔드포인트 (Controller, Request/Response DTO)
```

## 로컬 개발 환경 설정

### 1. 필수 소프트웨어

- JDK 17 이상
- Docker & Docker Compose

### 2. 데이터베이스 및 Redis 실행

```bash
# 프로젝트 루트에서 실행
docker-compose up -d

# 컨테이너 상태 확인
docker ps

# 로그 확인
docker-compose logs -f
```

**생성되는 컨테이너:**
- `library-postgres` - PostgreSQL 14 (port 5432)
- `library-redis` - Redis 7 (port 6379)

### 3. 애플리케이션 실행

```bash
cd backend

# 빌드
./gradlew build

# 개발 서버 실행 (local 프로필)
./gradlew bootRun

# 또는 JAR 파일 실행
java -jar build/libs/seoul-library-search-0.0.1-SNAPSHOT.jar
```

서버는 `http://localhost:8080`에서 실행됩니다.

### 4. Flyway 마이그레이션

Spring Boot 실행 시 자동으로 마이그레이션이 적용됩니다.

**마이그레이션 파일 위치:** `src/main/resources/db/migration/`

**네이밍 규칙:** `V{버전}__{설명}.sql`
- 예: `V1__init_schema.sql`

## 데이터베이스 스키마

| 테이블 | 설명 |
|--------|------|
| `users` | 사용자 계정 정보 |
| `books` | 도서 메타데이터 (ISBN, 제목, 저자 등) |
| `libraries` | 도서관 정보 (위치, 운영시간 등) |
| `library_books` | 도서관별 도서 소장/대여 정보 |
| `notifications` | 알림 신청 정보 |
| `search_history` | 검색 기록 |

상세 스키마: `src/main/resources/db/migration/V1__init_schema.sql` 참조

## Redis 캐시 전략

| 캐시 이름 | TTL | 용도 |
|----------|-----|------|
| `bookSearch` | 1시간 | 도서 검색 결과 |
| `libraryList` | 24시간 | 도서관 목록 |
| `bookstorePrice` | 6시간 | 서점 가격 정보 |

**설정 파일:** `src/main/java/com/library/infrastructure/config/RedisCacheConfig.java`

## 주요 Gradle 명령어

```bash
# 빌드 (테스트 제외)
./gradlew build -x test

# 테스트 실행
./gradlew test

# 특정 테스트만 실행
./gradlew test --tests "com.library.*"

# 코드 컴파일만
./gradlew classes

# 의존성 확인
./gradlew dependencies

# 클린 빌드
./gradlew clean build
```

## 환경 설정

### application.yml (공통 설정)

```yaml
spring:
  application:
    name: seoul-library-search
  jpa:
    hibernate:
      ddl-auto: validate  # Flyway 사용으로 validate만
  flyway:
    enabled: true
    locations: classpath:db/migration
```

### application-local.yml (로컬 개발 설정)

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/library_db
    username: admin
    password: password
  data:
    redis:
      host: localhost
      port: 6379
```

## 테스트

### 단위 테스트
- JUnit 5 + Mockito
- 목표 커버리지: 80%+

### 통합 테스트
- Spring Boot Test + TestContainers
- MockMvc (API 엔드포인트 테스트)

## 문서

- **PRD:** `docs/PRD.md` - 제품 요구사항
- **TRD:** `docs/TRD.md` - 기술 요구사항
- **TASKS:** `docs/TASKS.md` - 태스크 목록
- **DECISION_LOG:** `docs/DECISION_LOG.md` - 의사결정 기록

## 트러블슈팅

### PostgreSQL 연결 실패
```bash
# 컨테이너 상태 확인
docker ps

# PostgreSQL 로그 확인
docker logs library-postgres

# 컨테이너 재시작
docker-compose restart postgres
```

### Redis 연결 실패
```bash
# Redis 로그 확인
docker logs library-redis

# Redis CLI 접속 테스트
docker exec -it library-redis redis-cli ping
# 응답: PONG
```

### Flyway 마이그레이션 오류
```bash
# 마이그레이션 상태 확인 (Gradle 플러그인 필요)
./gradlew flywayInfo

# 마이그레이션 초기화 (주의: 개발 환경에서만)
# DROP DATABASE library_db; CREATE DATABASE library_db;
```

## 라이선스

MIT License
