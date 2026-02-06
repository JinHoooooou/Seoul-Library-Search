-- LibraryBook 엔티티 개선: 소장 부수 필드 추가

-- total_copies, available_copies 컬럼 추가
ALTER TABLE library_books
  ADD COLUMN total_copies INTEGER NOT NULL DEFAULT 1;

ALTER TABLE library_books
  ADD COLUMN available_copies INTEGER NOT NULL DEFAULT 1;

-- created_at 컬럼 추가
ALTER TABLE library_books
  ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;

-- status 컬럼 타입 변경 및 기본값 설정
ALTER TABLE library_books
ALTER
COLUMN status TYPE VARCHAR(20);

-- 기존 데이터의 status를 enum 값으로 변경
UPDATE library_books
SET status = CASE
               WHEN status = 'available' THEN 'AVAILABLE'
               WHEN status = 'on_loan' THEN 'ON_LOAN'
               WHEN status = 'reserved' THEN 'RESERVED'
               ELSE 'AVAILABLE'
  END;

-- 인덱스 추가
CREATE INDEX IF NOT EXISTS idx_library_book_status ON library_books(status);
CREATE INDEX IF NOT EXISTS idx_library_book_library ON library_books(library_id);
CREATE INDEX IF NOT EXISTS idx_library_book_book ON library_books(book_id);

-- 제약조건: available_copies <= total_copies
ALTER TABLE library_books
  ADD CONSTRAINT chk_available_copies CHECK (available_copies <= total_copies AND available_copies >= 0);
