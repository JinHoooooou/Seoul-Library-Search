# 로컬 개발 환경 실행 가이드

이 문서는 서울 공공 도서관 책 검색 서비스를 로컬 환경에서 실행하는 방법을 안내합니다.

## 사전 요구사항

### 필수 소프트웨어
- **Java JDK**: 17 이상 (현재 21 사용)
- **Node.js**: 20.16.0 이상 (20.19+ 권장)
- **Docker**: 최신 버전
- **Docker Compose**: 최신 버전
- **Git**: 최신 버전

### 설치 확인

```bash
# Java 버전 확인
java -version

# Node.js 버전 확인
node -version

# Docker 버전 확인
docker --version
docker-compose --version
```

---

## 실행 순서

### 1단계: 데이터베이스 및 캐시 서버 실행 (Docker Compose)

프로젝트 루트 디렉토리에서 실행:

```bash
# PostgreSQL 14 + Redis 7 실행
docker-compose up -d

# 컨테이너 실행 확인
docker-compose ps
```

**실행 결과:**
```
NAME                IMAGE               STATUS
library-postgres    postgres:14         Up
library-redis       redis:7-alpine      Up
```

**포트:**
- PostgreSQL: `localhost:5432`
- Redis: `localhost:6379`

#### 데이터베이스 연결 확인

```bash
# PostgreSQL 연결 테스트
docker exec -it library-postgres psql -U admin -d library_db -c "SELECT version();"

# Redis 연결 테스트
docker exec -it library-redis redis-cli ping
# 응답: PONG
```

#### 트러블슈팅: 포트 충돌

만약 5432 또는 6379 포트가 이미 사용 중이라면:

```bash
# 포트 사용 확인
netstat -ano | findstr :5432
netstat -ano | findstr :6379

# docker-compose.yml에서 포트 변경
# 예: 5432:5432 → 5433:5432
```

---

### 2단계: Backend 실행 (Spring Boot)

#### 방법 1: Gradle Wrapper 사용 (권장)

```bash
cd backend

# 빌드 (테스트 제외)
./gradlew build -x test

# 개발 서버 실행
./gradlew bootRun
```

#### 방법 2: IDE 사용

IntelliJ IDEA 또는 Eclipse에서:
1. `backend/` 디렉토리를 프로젝트로 열기
2. `src/main/java/com/library/LibraryApplication.java` 실행
3. Run Configuration에서 Active Profile: `local` 설정

**실행 확인:**

브라우저 또는 curl로 헬스 체크:

```bash
curl http://localhost:8080/api/v1/health
```

**응답 예시:**
```json
{
  "status": "UP",
  "service": "Seoul Library Search Service",
  "timestamp": "2026-02-02T10:30:00",
  "message": "Backend server is running"
}
```

**로그 확인:**

터미널에서 다음과 같은 로그가 출력되어야 합니다:````

```
Started LibraryApplication in 3.456 seconds (process running for 4.123)
Tomcat started on port 8080 (http)
```````

#### 트러블슈팅

**문제:** `Connection refused to PostgreSQL`

```bash
# Docker 컨테이너 재시작
docker-compose restart library-postgres

# application-local.yml 확인
# datasource.url이 localhost:5432인지 확인
```

**문제:** `BUILD FAILED`

```bash
# Gradle 캐시 삭제 후 재빌드
./gradlew clean build -x test
```

---

### 3단계: Frontend 실행 (React + Vite)

새 터미널 창에서:

```bash
cd frontend

# 의존성 설치 (최초 1회)
npm install

# 개발 서버 실행
npm run dev
```

**실행 확인:**

터미널에 다음과 같은 메시지가 출력됩니다:

```
VITE v7.2.4  ready in 1234 ms

➜  Local:   http://localhost:5173/
➜  Network: use --host to expose
➜  press h + enter to show help
```

브라우저에서 `http://localhost:5173` 접속

**화면 확인:**
- 7개 라우트가 정의되어 있으며, 각 페이지는 placeholder 상태입니다.
- Header/Footer는 아직 구현되지 않았습니다 (TASK-041 이후).

#### API 프록시 확인

Frontend에서 Backend API를 호출할 때 `/api` 경로는 자동으로 `http://localhost:8080/api`로 프록시됩니다.

**테스트:**

브라우저 개발자 도구 콘솔에서:

```javascript
fetch('/api/v1/health')
  .then(res => res.json())
  .then(data => console.log(data));
```

**응답:**
```json
{
  "status": "UP",
  "service": "Seoul Library Search Service",
  "timestamp": "2026-02-02T10:30:00",
  "message": "Backend server is running"
}
```

#### 트러블슈팅

**문제:** `EADDRINUSE: address already in use :::5173`

```bash
# 5173 포트를 사용하는 프로세스 확인
netstat -ano | findstr :5173

# 프로세스 종료 또는 다른 포트 사용
npm run dev -- --port 5174
```

**문제:** `npm install` 실패

```bash
# npm 캐시 삭제 후 재설치
npm cache clean --force
rm -rf node_modules package-lock.json
npm install
```

---

## 전체 실행 확인 체크리스트

### Backend

- [ ] Docker Compose 실행 (`docker-compose ps`로 확인)
- [ ] PostgreSQL 연결 확인 (docker exec psql)
- [ ] Redis 연결 확인 (docker exec redis-cli ping)
- [ ] Backend 서버 실행 (port 8080)
- [ ] 헬스 체크 API 호출 성공 (`/api/v1/health`)

### Frontend

- [ ] npm install 완료
- [ ] Vite 개발 서버 실행 (port 5173)
- [ ] 브라우저에서 `http://localhost:5173` 접속
- [ ] API 프록시 동작 확인 (`fetch('/api/v1/health')`)

---

## 개발 워크플로우

### 일반적인 개발 시작 순서

```bash
# 1. Docker 서비스 시작
docker-compose up -d

# 2. Backend 실행 (터미널 1)
cd backend && ./gradlew bootRun

# 3. Frontend 실행 (터미널 2)
cd frontend && npm run dev

# 4. 브라우저에서 http://localhost:5173 접속
```

### 개발 종료

```bash
# Frontend 종료: Ctrl + C

# Backend 종료: Ctrl + C

# Docker 서비스 종료
docker-compose down

# (선택) 볼륨까지 삭제 (데이터 초기화)
docker-compose down -v
```

---

## 데이터베이스 스키마 확인

Flyway 마이그레이션이 자동 실행되며, 6개 테이블이 생성됩니다:

```bash
# PostgreSQL 컨테이너 접속
docker exec -it library-postgres psql -U admin -d library_db

# 테이블 목록 확인
\dt

# 특정 테이블 스키마 확인
\d users
\d books
\d libraries
\d library_books
\d notifications
\d search_history

# 종료
\q
```

**마이그레이션 히스토리 확인:**

```sql
SELECT * FROM flyway_schema_history;
```

---

## 환경 변수 (선택)

기본 설정은 `application-local.yml`에 있지만, 필요시 환경 변수로 오버라이드할 수 있습니다:

```bash
# Backend
export SPRING_PROFILES_ACTIVE=local
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/library_db
export SPRING_DATASOURCE_USERNAME=library_user
export SPRING_DATASOURCE_PASSWORD=library_password
export SPRING_DATA_REDIS_HOST=localhost
export SPRING_DATA_REDIS_PORT=6379
```

---

## 로그 확인

### Backend 로그

실행 중인 터미널에서 실시간 로그 확인 또는:

```bash
# 로그 파일 위치 (설정에 따라 다름)
tail -f backend/logs/application.log
```

### Frontend 로그

브라우저 개발자 도구 Console 탭에서 확인

---

## 다음 단계

현재 Backend에는 헬스 체크 엔드포인트만 구현되어 있습니다.

**Backend 개발 시작:** TASK-006부터 도메인 엔티티 구현
**Frontend 개발 시작:** TASK-041부터 공통 컴포넌트 구현

실제 API 엔드포인트는 TASK-022부터 구현됩니다.

---

## 문제 해결

### PostgreSQL 연결 실패

```bash
# 1. 컨테이너 상태 확인
docker-compose ps

# 2. 컨테이너 로그 확인
docker-compose logs library-postgres

# 3. 재시작
docker-compose restart library-postgres
```

### Redis 연결 실패

```bash
# 1. 컨테이너 상태 확인
docker-compose ps

# 2. Redis CLI 접속 테스트
docker exec -it library-redis redis-cli ping

# 3. 재시작
docker-compose restart library-redis
```

### Gradle 빌드 실패

```bash
# 1. Gradle 캐시 삭제
./gradlew clean

# 2. 의존성 다시 다운로드
./gradlew build --refresh-dependencies -x test
```

### npm install 실패

```bash
# 1. Node.js 버전 확인 (20.19+ 권장)
node -v

# 2. npm 캐시 삭제
npm cache clean --force

# 3. node_modules 삭제 후 재설치
rm -rf node_modules package-lock.json
npm install
```

---

**참조 문서:**
- Backend 개발 가이드: `backend/README.md`
- Frontend 개발 가이드: `frontend/README.md`
- 프로젝트 전체 가이드: `CLAUDE.md`
