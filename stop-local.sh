#!/bin/bash

# 서울 공공 도서관 책 검색 서비스 - 로컬 종료 스크립트

echo "========================================="
echo "서울 공공 도서관 책 검색 서비스"
echo "로컬 개발 환경 종료"
echo "========================================="
echo ""

echo "Docker Compose 종료 중..."
docker-compose down

echo ""
echo "========================================="
echo "종료 완료!"
echo ""
echo "데이터를 유지하려면 'docker-compose down'만 실행"
echo "데이터를 삭제하려면 'docker-compose down -v' 실행"
echo "========================================="
