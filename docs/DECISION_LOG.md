# 서울 공공 도서관 책 검색 서비스
## Decision Log (의사결정 기록)

**최종 갱신일:** 2026년 1월 30일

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

## 변경 이력 (Changelog)

| 일시 | 변경 대상 | 변경 내용 |
|------|----------|----------|
| 2026-01-30 | PRD.md | 개발 일정 9-Phase 15주로 갱신 |
| 2026-01-30 | TRD.md | 기술 스택 Spring Boot 기준 전면 갱신 (18곳) |
| 2026-01-30 | TASKS.md | PostgreSQL 14+, 신규 태스크 3개, 집계 갱신 |
| 2026-01-30 | CLAUDE.md | 신규 생성 (PRD/TRD/TASKS 기반 프로젝트 컨텍스트) |
| 2026-01-30 | backend/ | TASK-001 완료 - Spring Boot 3.5.10 프로젝트 생성, Clean Architecture 구조 |

---

**문서 끝**
