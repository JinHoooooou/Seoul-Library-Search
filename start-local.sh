#!/bin/bash

# 서울 공공 도서관 책 검색 서비스 - 로컬 실행 스크립트

set -e

echo "========================================="
echo "서울 공공 도서관 책 검색 서비스"
echo "로컬 개발 환경 시작"
echo "========================================="
echo ""

# 1. Docker Compose 실행
echo "[1/4] Docker Compose 시작 (PostgreSQL + Redis)..."
docker-compose up -d

echo "컨테이너 상태 확인 중..."
sleep 3
docker-compose ps

echo ""

# 2. PostgreSQL 연결 확인
echo "[2/4] PostgreSQL 연결 확인..."
until docker exec library-postgres pg_isready -U admin > /dev/null 2>&1; do
  echo "PostgreSQL이 준비될 때까지 대기 중..."
  sleep 2
done
echo "✓ PostgreSQL 준비 완료"

# 3. Redis 연결 확인
echo "[3/4] Redis 연결 확인..."
until docker exec library-redis redis-cli ping > /dev/null 2>&1; do
  echo "Redis가 준비될 때까지 대기 중..."
  sleep 2
done
echo "✓ Redis 준비 완료"

echo ""
echo "[4/4] Backend 및 Frontend 실행 안내"
echo ""
echo "========================================="
echo "다음 단계를 진행하세요:"
echo "========================================="
echo ""
echo "1. Backend 실행 (새 터미널):"
echo "   cd backend && ./gradlew bootRun"
echo ""
echo "2. Frontend 실행 (새 터미널):"
echo "   cd frontend && npm run dev"
echo ""
echo "3. 브라우저 접속:"
echo "   Frontend: http://localhost:5173"
echo "   Backend Health Check: http://localhost:8080/api/v1/health"
echo ""
echo "========================================="
echo "개발 환경 준비 완료!"
echo "========================================="
