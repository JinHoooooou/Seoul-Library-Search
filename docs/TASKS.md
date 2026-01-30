# 서울 공공 도서관 책 검색 서비스
## TASKS Document (Backend + Frontend)

**버전:** 2.0  
**작성일:** 2026년 1월 29일  
**상태:** Draft

---

이 문서는 Backend와 Frontend 작업을 모두 포함한 통합 태스크 목록입니다.

## 태스크 요약

**전체 태스크:** 88개
- Backend: 44개
- Frontend: 29개
- 공통/통합: 15개

**총 예상 소요 기간:** 약 117일 (약 23주)

---

## 1. 프로젝트 초기 설정 (5개 태스크, 4일)

### TASK-001: Backend 프로젝트 환경 구성
**우선순위:** P0 | **소요:** 1일 | **담당:** Backend

**작업:**
- Spring Boot 3.2.x 프로젝트 생성
- Gradle 빌드 설정
- 클린 아키텍처 패키지 구조 설계 (domain, application, infrastructure, presentation)
- application.yml 기본 설정

**참조:** TRD 2.1, 3

---

### TASK-002: 데이터베이스 환경 구성  
**우선순위:** P0 | **소요:** 0.5일 | **담당:** Backend

**작업:**
- PostgreSQL 14+ 설치 및 설정
- JPA, Flyway 마이그레이션 설정
- 초기 스키마 생성

**참조:** TRD 3, 4

---

### TASK-003: 캐싱 인프라 구성
**우선순위:** P1 | **소요:** 0.5일 | **담당:** Backend

**작업:**
- Redis 7 설치 및 Spring Data Redis 설정
- 캐시 매니저 구성

**참조:** TRD 3

---

### TASK-004: Frontend 프로젝트 초기 설정
**우선순위:** P0 | **소요:** 1일 | **담당:** Frontend

**작업:**
- React 18+ (Vite) + TypeScript 프로젝트 생성
- 디렉토리 구조 설계 (components, pages, services, stores)
- React Router v6 설정

**참조:** TRD 3, PRD 6.2

---

### TASK-005: Frontend UI 및 상태관리 설정
**우선순위:** P0 | **소요:** 1일 | **담당:** Frontend

**작업:**
- Material-UI/Tailwind CSS 설치
- Zustand/Redux Toolkit 상태관리 설정
- Axios 설정 (인터셉터, 에러 핸들링)

**참조:** TRD 3, PRD 6.2

---

## 2. Backend - 도메인 모델 (6개 태스크, 6일)

### TASK-006~011: 도메인 엔티티 구현
**우선순위:** P0(3개), P1(1개), P2(2개) | **소요:** 각 0.5~1일

**구현 엔티티:**
- Book (ISBN, Title, Author, Publisher VO 포함)
- Library (Location, Address, OperatingHours VO)
- BookInventory (대여 상태 관리, 연관관계 매핑)
- SearchHistory (검색 타입, 최근 10개 조회)
- User (Email, EncryptedPassword, Role)
- Notification (알림 타입, 상태 관리, 이벤트)

**참조:** TRD 4, PRD 3

---

## 3. Backend - 외부 API 연동 (5개 태스크, 6일)

### TASK-012~016: API 클라이언트 구현
**우선순위:** P0(1개), P1(4개) | **소요:** 각 1~2일

**구현 API:**
- 서울시 공공도서관 API (WebClient, 재시도 로직)
- 교보문고 API (가격, 재고)
- 알라딘 API (신간/중고)
- YES24 API (가격, 재고)
- Kakao/Naver Map API (주소-좌표 변환, 거리 계산)

**참조:** TRD 외부 연동, PRD 3.2, 3.4

---

## 4. Backend - 서비스 계층 (5개 태스크, 10.5일)

### TASK-017~021: 비즈니스 로직 구현
**우선순위:** P0(2개), P1(2개), P2(1개) | **소요:** 각 1.5~3일

**구현 서비스:**
- BookSearchService (검색, 자동완성, 정렬, 페이지네이션)
- BookInventoryService (재고 조회, 대여 가능 판단, 동기화)
- LibraryService (목록, 위치 기반 정렬, 필터링)
- BookstoreService (병렬 조회, 가격 비교, 부분 실패 처리)
- NotificationService (알림 신청, 발송, 비동기 처리)

**참조:** TRD 도메인, PRD 3, 6.1

---

## 5. Backend - API 엔드포인트 (8개 태스크, 8.5일)

### TASK-022~029: REST API 구현
**우선순위:** P0(3개), P1(3개), P2(2개) | **소요:** 각 0.5~1.5일

**구현 API:**
- GET /api/v1/books/search (검색)
- GET /api/v1/books/{id} (도서 상세)
- GET /api/v1/books/{id}/libraries (소장 정보)
- GET /api/v1/libraries (목록)
- GET /api/v1/libraries/{id} (상세)
- GET /api/v1/bookstores/search (서점 검색)
- POST/GET/DELETE /api/v1/notifications (알림 관리)
- POST /api/v1/auth/* (회원가입, 로그인, 토큰 갱신)

**참조:** TRD 5, PRD 3

---

## 6. Backend - 배치 & 최적화 (5개 태스크, 6일)

### TASK-030~034
**우선순위:** P0(1개), P1(4개) | **소요:** 0.5~2일

**작업:**
- 도서관 데이터 동기화 배치 (Spring Batch, 1시간 주기)
- 반납 감지 배치 (상태 변경 감지, 알림 트리거)
- 검색 결과 캐싱 (Redis, TTL 1시간)
- 도서관 정보 캐싱 (캐시 워밍)
- DB 쿼리 최적화 (인덱스, N+1 해결)

**참조:** TRD 캐싱, PRD 6.1

---

## 7. Backend - 보안 & 모니터링 (6개 태스크, 7일)

### TASK-035~040
**우선순위:** P1(4개), P2(2개) | **소요:** 1~2일

**작업:**
- JWT 인증 시스템 (토큰 발급/검증, Refresh Token)
- RBAC 권한 관리 (Role 기반 접근 제어)
- 개인정보 암호화 (AES-256, AttributeConverter)
- 로깅 (SLF4J + Logback, JSON 포맷, MDC)
- 메트릭 수집 (Actuator + Prometheus + Grafana)
- 에러 추적 (Sentry)

**참조:** TRD 보안, 모니터링, PRD 6.3

---

## 8. Frontend - 기본 구조 (4개 태스크, 4일)

### TASK-041~044
**우선순위:** P0 | **소요:** 각 1일

**작업:**
- 라우팅 구조 설계 (React Router, Protected Route)
- API 통신 레이어 (Axios 인스턴스, 인터셉터)
- 전역 상태 관리 (Zustand, 로컬 스토리지 연동)
- Header/Navigation (반응형, 사용자 정보 표시)

**참조:** PRD 4, TRD 2.1

---

## 9. Frontend - 공통 컴포넌트 (5개 태스크, 4.5일)

### TASK-045~049
**우선순위:** P0(4개), P1(1개) | **소요:** 0.5~1일

**작업:**
- Footer 컴포넌트
- Loading/Error/Toast 컴포넌트
- BookCard 컴포넌트 (표지, 제목, 저자, 대여 상태)
- SearchBar (자동완성, 최근 검색어, Debounce)
- Pagination 컴포넌트

**참조:** PRD 3.1, 6.2

---

## 10. Frontend - 주요 페이지 (6개 태스크, 11일)

### TASK-050~055
**우선순위:** P0(2개), P1(2개), P2(2개) | **소요:** 1~2일

**작업:**
- 홈/검색 페이지 (검색, 정렬, 필터, 페이지네이션)
- 도서 상세 페이지 (도서 정보, 도서관 소장 테이블, 서점 정보)
- 도서관 목록 페이지 (필터, 정렬, 지도 뷰)
- 도서관 상세 페이지 (정보, 지도, 길찾기)
- 알림 관리 페이지 (목록, 취소)
- 로그인/회원가입 페이지 (검증, 에러 처리)

**참조:** PRD 3, 4

---

## 11. Frontend - 기능 통합 (5개 태스크, 9.5일)

### TASK-056~060
**우선순위:** P0(2개), P1(1개), P2(2개) | **소요:** 1.5~2일

**작업:**
- 도서 검색 API 통합 (자동완성, 히스토리, 캐싱)
- 도서 상세 조회 API 통합 (도서관/서점 정보)
- 도서관 목록 & 지도 통합 (Geolocation, Kakao/Naver Map)
- 알림 관리 API 통합 (신청, 조회, 취소)
- 사용자 인증 API 통합 (JWT, 자동 로그인, Protected Route)

**참조:** PRD 3, TRD 5

---

## 12. Frontend - UI/UX 개선 (4개 태스크, 6.5일)

### TASK-061~064
**우선순위:** P1 | **소요:** 1~2일

**작업:**
- 반응형 디자인 최적화 (모바일, 태블릿, 데스크톱)
- 접근성(A11y) 개선 (WCAG 2.1 AA, 키보드, 스크린 리더)
- 성능 최적화 (코드 스플리팅, 이미지 최적화, useMemo/Callback)
- 사용자 피드백 개선 (Skeleton UI, Toast, Ripple, 애니메이션)

**참조:** PRD 6.1, 6.2

---

## 13. 테스트 (5개 태스크, 13일)

### TASK-065~069
**우선순위:** P0(2개), P1(3개) | **소요:** 2~3일

**작업:**
- Backend 단위 테스트 (JUnit 5, Mockito, 커버리지 80%+)
- Backend 통합 테스트 (MockMvc, TestContainers, 커버리지 90%+)
- Backend 성능 테스트 (JMeter/Gatling, 동시 500명)
- Frontend 컴포넌트 테스트 (React Testing Library, 커버리지 70%+)
- Frontend E2E 테스트 (Cypress/Playwright, 주요 시나리오)

**참조:** TRD 10, PRD 4, 6.1

---

## 14. 배포 & 운영 (5개 태스크, 8일)

### TASK-070~074
**우선순위:** P1 | **소요:** 1~2일

**작업:**
- Backend CI/CD (GitHub Actions, Docker 빌드, AWS ECS 배포)
- Frontend CI/CD (빌드, S3+CloudFront 배포, 캐시 무효화)
- Docker 컨테이너화 (멀티 스테이지, Compose, 헬스 체크)
- AWS 인프라 (VPC, EC2/ECS, RDS, ElastiCache, S3, Route 53)
- 운영 매뉴얼 (배포, 트러블슈팅, 모니터링, 백업/복구)

**참조:** TRD 11, 12

---

## 15. 문서화 (5개 태스크, 6일)

### TASK-075~079
**우선순위:** P0(1개), P1(3개), P2(1개) | **소요:** 1~2일

**작업:**
- API 문서 (SpringDoc OpenAPI, Swagger UI, Postman Collection)
- 아키텍처 문서 (다이어그램, ERD, 클린 아키텍처 설명)
- Frontend 컴포넌트 문서 (Storybook)
- README & 개발자 가이드 (환경 설정, 빌드, 코딩 컨벤션)
- 사용자 가이드 (기능 설명, FAQ, 도움말 페이지)

**참조:** TRD 5, PRD 1, 4

---

## 우선순위별 집계

| 우선순위 | Backend | Frontend | 공통 | 합계 | 예상 소요 (일) |
|---------|---------|----------|------|------|---------------|
| **P0** | 18 | 13 | 5 | 36 | 49 |
| **P1** | 18 | 14 | 8 | 40 | 50 |
| **P2** | 8 | 2 | 2 | 12 | 18 |
| **합계** | **44** | **29** | **15** | **88** | **117** |

## 역할별 워크로드

| 역할 | 태스크 수 | 예상 소요 (일) | 비고 |
|------|----------|---------------|------|
| Backend Developer | 44 | 68.5 | Java Spring Boot, OOP, Clean Architecture |
| Frontend Developer | 29 | 39 | React, TypeScript, UI/UX |
| DevOps | 4 | 5.5 | CI/CD, AWS 인프라 |
| 공통/인프라 | 11 | 4 | SMS/이메일, 기술 문서, 가이드 |

## Phase별 일정 (총 약 15주)

| Phase | 내용 | 기간 | 주요 마일스톤 |
|-------|------|------|--------------|
| **1** | 프로젝트 초기 설정 | 1주 | 환경 구성 완료 |
| **2** | Backend 도메인 & API 연동 | 2주 | 도메인 모델, 외부 API 완료 |
| **3** | Backend 서비스 & API | 2주 | 비즈니스 로직, REST API 완료 |
| **4** | Backend 배치 & 보안 | 2주 | 동기화, 캐싱, 인증 완료 |
| **5** | Frontend 기본 구조 | 1주 | 라우팅, 상태관리, 공통 컴포넌트 |
| **6** | Frontend 페이지 개발 | 2주 | 주요 페이지 구현 |
| **7** | Frontend 기능 통합 | 1.5주 | API 통합, UI/UX 개선 |
| **8** | 통합 테스트 | 2주 | Backend/Frontend 테스트 |
| **9** | 배포 & 문서화 | 1.5주 | CI/CD, 인프라, 문서 완료 |

## 마일스톤

| 마일스톤 | 예상 완료 | 주요 산출물 |
|---------|----------|-----------|
| **M1** | Week 6 | Backend MVP (검색, 조회 API) |
| **M2** | Week 9 | Frontend MVP (검색, 상세 페이지) |
| **M3** | Week 11 | Backend/Frontend 통합 완료 |
| **M4** | Week 13 | 테스트 완료, 스테이징 배포 |
| **M5** | Week 15 | 프로덕션 출시 |

---

## 16. 추가 기능 태스크 (3개 태스크, 5.5일)

### TASK-080: 검색어 자동완성 데이터 구축 및 API 구현
**우선순위:** P1 | **소요:** 2일 | **담당:** Backend

**작업:**
- 도서명/저자명 기반 자동완성 인덱스 구축 (PostgreSQL Full-Text Search 또는 Elasticsearch)
- GET /api/v1/books/autocomplete 엔드포인트 구현
- Debounce 적용, 최대 10개 후보 반환
- Redis 캐싱 (TTL 1시간)

**참조:** PRD 3.1, TRD 5

---

### TASK-081: 지도 길찾기 연동
**우선순위:** P1 | **소요:** 1.5일 | **담당:** Frontend

**작업:**
- Kakao/Naver Map 길찾기 API 연동
- 도서관 상세 페이지에서 "길찾기" 버튼 → 지도 앱 연동
- 사용자 현재 위치 → 도서관 경로 표시
- 모바일 환경에서 네이티브 지도 앱 딥링크 지원

**참조:** PRD 3.3, TRD 6.3

---

### TASK-082: SMS/이메일 발송 인프라 구축
**우선순위:** P1 | **소요:** 2일 | **담당:** 공통

**작업:**
- AWS SNS 기반 SMS 발송 모듈 구현
- AWS SES 또는 SMTP 기반 이메일 발송 모듈 구현
- 발송 채널별 템플릿 관리 (반납 알림, 회원가입 인증 등)
- 발송 실패 시 재시도 로직 (최대 3회)
- 발송 로그 기록 및 모니터링

**참조:** PRD 3.5, TRD 6.4

---

## 리스크 관리

| 리스크 | 영향도 | 대응 방안 |
|--------|-------|----------|
| 외부 API 제공 중단 | 높음 | 대체 API 확보, 에러 핸들링 강화, 캐싱 |
| 성능 목표 미달성 | 중간 | 조기 성능 테스트, 캐싱 전략, 쿼리 최적화 |
| 일정 지연 | 중간 | P2 태스크 후순위, 리소스 추가 투입 |
| 기술적 난이도 | 낮음 | 기술 스파이크, 커뮤니티/전문가 자문 |

---

**문서 끝**
