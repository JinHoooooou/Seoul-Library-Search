@echo off
chcp 65001 > nul
setlocal

echo =========================================
echo 서울 공공 도서관 책 검색 서비스
echo 로컬 개발 환경 시작
echo =========================================
echo.

REM 1. Docker Compose 실행
echo [1/4] Docker Compose 시작 (PostgreSQL + Redis)...
docker-compose up -d

echo 컨테이너 상태 확인 중...
timeout /t 3 /nobreak > nul
docker-compose ps

echo.

REM 2. PostgreSQL 연결 확인
echo [2/4] PostgreSQL 연결 확인...
:wait_postgres
docker exec library-postgres pg_isready -U admin > nul 2>&1
if errorlevel 1 (
    echo PostgreSQL이 준비될 때까지 대기 중...
    timeout /t 2 /nobreak > nul
    goto wait_postgres
)
echo ✓ PostgreSQL 준비 완료

REM 3. Redis 연결 확인
echo [3/4] Redis 연결 확인...
:wait_redis
docker exec library-redis redis-cli ping > nul 2>&1
if errorlevel 1 (
    echo Redis가 준비될 때까지 대기 중...
    timeout /t 2 /nobreak > nul
    goto wait_redis
)
echo ✓ Redis 준비 완료

echo.
echo [4/4] Backend 및 Frontend 실행 안내
echo.
echo =========================================
echo 다음 단계를 진행하세요:
echo =========================================
echo.
echo 1. Backend 실행 (새 터미널):
echo    cd backend ^&^& gradlew.bat bootRun
echo.
echo 2. Frontend 실행 (새 터미널):
echo    cd frontend ^&^& npm run dev
echo.
echo 3. 브라우저 접속:
echo    Frontend: http://localhost:5173
echo    Backend Health Check: http://localhost:8080/api/v1/health
echo.
echo =========================================
echo 개발 환경 준비 완료!
echo =========================================

endlocal
pause
