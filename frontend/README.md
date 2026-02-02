# 서울 공공 도서관 책 검색 서비스 - Frontend

React + TypeScript + Vite 기반 SPA (Single Page Application)

## 기술 스택

### Core
- **React** 19.2.0 - UI 라이브러리
- **TypeScript** 5.9.3 - 타입 안전성
- **Vite** 7.2.4 - 빌드 도구 및 개발 서버

### Routing & State
- **React Router** 7.13.0 - 클라이언트 사이드 라우팅
- **Zustand** 5.0.3 - 경량 상태 관리 (인증, 검색 기록, UI 상태)

### HTTP & Styling
- **Axios** 1.7.9 - HTTP 클라이언트 (JWT 인터셉터, 에러 핸들링)
- **Tailwind CSS** 3.4.17 - 유틸리티 기반 CSS 프레임워크

## 프로젝트 구조

```
frontend/
├── public/               # 정적 파일
├── src/
│   ├── components/       # React 컴포넌트
│   │   └── common/       # 공통 컴포넌트 (Header, Footer, Toast 등)
│   ├── pages/            # 페이지 컴포넌트
│   │   ├── Home.tsx
│   │   ├── BookDetail.tsx
│   │   ├── Libraries.tsx
│   │   ├── LibraryDetail.tsx
│   │   ├── Notifications.tsx
│   │   ├── LoginPage.tsx
│   │   └── SignupPage.tsx
│   ├── services/         # API 서비스 레이어
│   │   ├── api.ts        # Axios 인스턴스 (인터셉터 설정)
│   │   ├── authService.ts
│   │   ├── bookService.ts
│   │   ├── libraryService.ts
│   │   └── notificationService.ts
│   ├── stores/           # Zustand 스토어
│   │   ├── authStore.ts  # 사용자 인증 상태
│   │   ├── searchStore.ts # 검색 기록 (최대 10개)
│   │   └── uiStore.ts    # 로딩, Toast, 모바일 메뉴
│   ├── types/            # TypeScript 타입 정의
│   │   ├── user.ts
│   │   ├── book.ts
│   │   ├── library.ts
│   │   └── notification.ts
│   ├── hooks/            # 커스텀 훅
│   ├── utils/            # 유틸리티 함수
│   ├── App.tsx           # 루트 컴포넌트
│   ├── main.tsx          # 엔트리 포인트
│   └── index.css         # Tailwind directives
├── tailwind.config.js    # Tailwind 설정
├── postcss.config.js     # PostCSS 설정
├── vite.config.ts        # Vite 설정 (프록시, 경로 별칭)
└── package.json
```

## 주요 기능

### 1. Axios 인터셉터
- JWT 토큰 자동 헤더 추가
- 401 Unauthorized → 토큰 자동 갱신 시도
- 에러 메시지 추출 및 표준화

### 2. Zustand 스토어

#### authStore
- 사용자 정보, JWT 토큰 관리
- 로컬 스토리지 persist (새로고침 시 유지)

#### searchStore
- 검색 기록 최대 10개 저장
- 중복 제거, 최신순 정렬

#### uiStore
- 전역 로딩 상태
- Toast 메시지 (자동 제거)
- 모바일 메뉴 토글

### 3. API 서비스 레이어
- 인증: 로그인, 회원가입, 토큰 갱신
- 도서: 검색, 자동완성, 상세, 도서관 소장 정보, 서점 정보
- 도서관: 목록, 상세
- 알림: 신청, 조회, 취소

## 개발 환경 설정

### 1. 의존성 설치

```bash
npm install
```

### 2. 개발 서버 실행

```bash
npm run dev
```

개발 서버: http://localhost:5173
API 프록시: `/api` → `http://localhost:8080/api`

### 3. 빌드

```bash
npm run build
```

빌드 결과: `dist/` 디렉토리

### 4. 프로덕션 미리보기

```bash
npm run preview
```

## Vite 설정 (vite.config.ts)

```typescript
export default defineConfig({
  plugins: [react()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, './src'),  // @/ 경로 별칭
    },
  },
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080',       // Backend API
        changeOrigin: true,
      },
    },
  },
})
```

## Tailwind CSS 커스터마이징

`tailwind.config.js`에서 primary 컬러 팔레트 정의:

```javascript
theme: {
  extend: {
    colors: {
      primary: {
        500: '#3b82f6',
        600: '#2563eb',
        700: '#1d4ed8',
        // ...
      },
    },
  },
}
```

`src/index.css`에 커스텀 컴포넌트 클래스 정의:

```css
@layer components {
  .btn-primary { @apply bg-primary-600 text-white px-4 py-2 rounded-lg ... }
  .card { @apply bg-white rounded-lg shadow-md p-6; }
  .input-field { @apply w-full px-4 py-2 border ... }
}
```

## 스크립트

| 명령어 | 설명 |
|--------|------|
| `npm run dev` | 개발 서버 실행 (HMR) |
| `npm run build` | 프로덕션 빌드 (TypeScript 타입 체크 + Vite 빌드) |
| `npm run lint` | ESLint 검사 |
| `npm run preview` | 빌드 결과 미리보기 |

## 참조 문서

- [React 공식 문서](https://react.dev)
- [Vite 공식 문서](https://vite.dev)
- [Zustand 공식 문서](https://zustand.docs.pmnd.rs/)
- [Tailwind CSS 공식 문서](https://tailwindcss.com)
- [Axios 공식 문서](https://axios-http.com)

## 다음 단계 (TASK-006 이후)

- [ ] 공통 컴포넌트 구현 (Header, Footer, Loading, Toast, BookCard 등)
- [ ] 주요 페이지 구현 (검색, 상세, 도서관 목록/상세, 알림)
- [ ] API 통합 (도서 검색, 자동완성, 지도 API)
- [ ] 반응형 디자인 최적화
- [ ] 성능 최적화 (코드 스플리팅, 이미지 최적화)
- [ ] 테스트 작성 (React Testing Library, Cypress)
