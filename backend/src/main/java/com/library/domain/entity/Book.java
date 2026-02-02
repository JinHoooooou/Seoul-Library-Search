package com.library.domain.entity;

import com.library.domain.vo.Author;
import com.library.domain.vo.ISBN;
import com.library.domain.vo.Publisher;
import com.library.domain.vo.Title;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 도서 엔티티 - Value Object 패턴 적용 (ISBN, Title, Author, Publisher) - 불변성 보장을 위한 protected 생성자 - 비즈니스 로직 포함
 */
@Entity
@Table(name = "books", indexes = {
    @Index(name = "idx_book_title", columnList = "title"),
    @Index(name = "idx_book_author", columnList = "author")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "book_id")
    private Integer id;

    @Embedded
    private ISBN isbn;

    @Embedded
    private Title title;

    @Embedded
    private Author author;

    @Embedded
    private Publisher publisher;

    @Column(name = "published_date")
    private LocalDate publishedDate;

    @Column(name = "cover_image_url", columnDefinition = "TEXT")
    private String coverImageUrl;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 100)
    private String category;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Book 생성자
     * - Value Object를 통한 유효성 검증 보장
     */
    private Book(ISBN isbn, Title title, Author author, Publisher publisher,
        LocalDate publishedDate, String coverImageUrl, String description, String category) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.publisher = publisher;
        this.publishedDate = publishedDate;
        this.coverImageUrl = coverImageUrl;
        this.description = description;
        this.category = category;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Book 생성 팩토리 메서드
     */
    public static Book create(String isbn, String title, String author, String publisher,
        LocalDate publishedDate, String coverImageUrl, String description, String category) {
        return new Book(
            ISBN.of(isbn),
            Title.of(title),
            Author.of(author),
            Publisher.of(publisher),
            publishedDate,
            coverImageUrl,
            description,
            category
        );
    }

    /**
     * Book 생성 팩토리 메서드 (간편 버전)
     */
    public static Book create(String isbn, String title) {
        return create(isbn, title, null, null, null, null, null, null);
    }

    /**
     * 도서 정보 업데이트
     */
    public void update(String title, String author, String publisher,
        LocalDate publishedDate, String coverImageUrl, String description, String category) {
        if (title != null) {
            this.title = Title.of(title);
        }
        if (author != null) {
            this.author = Author.of(author);
        }
        if (publisher != null) {
            this.publisher = Publisher.of(publisher);
        }
        this.publishedDate = publishedDate;
        this.coverImageUrl = coverImageUrl;
        this.description = description;
        this.category = category;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 표지 이미지 URL 업데이트
     */
    public void updateCoverImage(String coverImageUrl) {
        this.coverImageUrl = coverImageUrl;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 설명 업데이트
     */
    public void updateDescription(String description) {
        this.description = description;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 제목에 키워드가 포함되는지 확인
     */
    public boolean titleContains(String keyword) {
        return title != null && title.contains(keyword);
    }

    /**
     * 저자명에 키워드가 포함되는지 확인
     */
    public boolean authorContains(String keyword) {
        return author != null && author.contains(keyword);
    }

    /**
     * 출판사명에 키워드가 포함되는지 확인
     */
    public boolean publisherContains(String keyword) {
        return publisher != null && publisher.contains(keyword);
    }

    /**
     * 특정 연도에 출판되었는지 확인
     */
    public boolean isPublishedIn(int year) {
        return publishedDate != null && publishedDate.getYear() == year;
    }

    /**
     * 신간인지 확인 (출판일 기준 1년 이내)
     */
    public boolean isNewRelease() {
        if (publishedDate == null) {
            return false;
        }
        LocalDate oneYearAgo = LocalDate.now().minusYears(1);
        return publishedDate.isAfter(oneYearAgo);
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return String.format("Book[id=%d, isbn=%s, title=%s, author=%s]",
            id, isbn, title, author);
    }
}
