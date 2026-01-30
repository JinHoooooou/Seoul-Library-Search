-- V1__init_schema.sql
-- 초기 데이터베이스 스키마 생성

-- ============================================
-- 1. users 테이블 - 사용자 계정 정보
-- ============================================
CREATE TABLE users (
    user_id    SERIAL       PRIMARY KEY,
    email      VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    name       VARCHAR(100),
    phone      VARCHAR(20),
    created_at TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- ============================================
-- 2. books 테이블 - 도서 메타데이터
-- ============================================
CREATE TABLE books (
    book_id         SERIAL       PRIMARY KEY,
    isbn            VARCHAR(13)  UNIQUE,
    title           VARCHAR(500) NOT NULL,
    author          VARCHAR(255),
    publisher       VARCHAR(255),
    published_date  DATE,
    cover_image_url TEXT,
    description     TEXT,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- ============================================
-- 3. libraries 테이블 - 서울시 공공 도서관 정보
-- ============================================
CREATE TABLE libraries (
    library_id      SERIAL       PRIMARY KEY,
    name            VARCHAR(255) NOT NULL,
    address         TEXT,
    phone           VARCHAR(20),
    latitude        DECIMAL(10, 8),
    longitude       DECIMAL(11, 8),
    operating_hours TEXT,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- ============================================
-- 4. library_books 테이블 - 도서관별 도서 소장/대여 정보
-- ============================================
CREATE TABLE library_books (
    library_book_id SERIAL      PRIMARY KEY,
    library_id      INTEGER     NOT NULL,
    book_id         INTEGER     NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'available',
    due_date        DATE,
    updated_at      TIMESTAMP   NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_library_books_library
        FOREIGN KEY (library_id) REFERENCES libraries(library_id),
    CONSTRAINT fk_library_books_book
        FOREIGN KEY (book_id) REFERENCES books(book_id),
    CONSTRAINT uq_library_book
        UNIQUE (library_id, book_id)
);

-- ============================================
-- 5. notifications 테이블 - 알림 신청 정보
-- ============================================
CREATE TABLE notifications (
    notification_id   SERIAL      PRIMARY KEY,
    user_id           INTEGER     NOT NULL,
    book_id           INTEGER     NOT NULL,
    library_id        INTEGER     NOT NULL,
    notification_type VARCHAR(20) NOT NULL,
    is_sent           BOOLEAN     NOT NULL DEFAULT FALSE,
    created_at        TIMESTAMP   NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_notifications_user
        FOREIGN KEY (user_id) REFERENCES users(user_id),
    CONSTRAINT fk_notifications_book
        FOREIGN KEY (book_id) REFERENCES books(book_id),
    CONSTRAINT fk_notifications_library
        FOREIGN KEY (library_id) REFERENCES libraries(library_id)
);

-- ============================================
-- 6. search_history 테이블 - 검색 히스토리
-- ============================================
CREATE TABLE search_history (
    search_id   SERIAL       PRIMARY KEY,
    user_id     INTEGER      NOT NULL,
    query       VARCHAR(500) NOT NULL,
    search_type VARCHAR(20),
    searched_at TIMESTAMP    NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_search_history_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- ============================================
-- 인덱스 (TRD 8.3)
-- ============================================
CREATE INDEX idx_books_isbn ON books(isbn);
CREATE INDEX idx_books_title ON books(title);
CREATE INDEX idx_library_books_library_id ON library_books(library_id);
CREATE INDEX idx_library_books_book_id ON library_books(book_id);
CREATE INDEX idx_notifications_user_id ON notifications(user_id);
CREATE INDEX idx_search_history_user_id ON search_history(user_id);
