package com.library.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 도서관별 도서 소장 엔티티 - 도서관과 도서의 다대다 관계를 1:N, N:1로 풀어낸 중간 엔티티 - 대여 상태(LoanStatus) 관리 - 반납 예정일 관리 - 비즈니스 로직 포함
 */
@Entity
@Table(name = "library_books",
    uniqueConstraints = @UniqueConstraint(columnNames = {"library_id", "book_id"}),
    indexes = {
        @Index(name = "idx_library_book_status", columnList = "status"),
        @Index(name = "idx_library_book_library", columnList = "library_id"),
        @Index(name = "idx_library_book_book", columnList = "book_id")
    })
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LibraryBook {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "library_book_id")
    private Integer id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "library_id", nullable = false)
  private Library library;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "book_id", nullable = false)
  private Book book;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", length = 20, nullable = false)
  private LoanStatus status;

  @Column(name = "total_copies", nullable = false)
  private Integer totalCopies;

  @Column(name = "available_copies", nullable = false)
  private Integer availableCopies;

  @Column(name = "due_date")
  private LocalDate dueDate;

  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @Column(name = "updated_at", nullable = false)
  private LocalDateTime updatedAt;

  /**
   * LibraryBook 생성자
   */
  private LibraryBook(Library library, Book book, Integer totalCopies) {
    this.library = library;
    this.book = book;
    this.totalCopies = totalCopies;
    this.availableCopies = totalCopies;
    this.status = LoanStatus.AVAILABLE;
    this.createdAt = LocalDateTime.now();
    this.updatedAt = LocalDateTime.now();
  }

  /**
   * LibraryBook 생성 팩토리 메서드
   */
  public static LibraryBook create(Library library, Book book, Integer totalCopies) {
    validateCopies(totalCopies);
    return new LibraryBook(library, book, totalCopies);
  }

  /**
   * 소장 부수 유효성 검증
   */
  private static void validateCopies(Integer copies) {
    if (copies == null || copies < 0) {
      throw new IllegalArgumentException("소장 부수는 0 이상이어야 합니다.");
    }
  }

  /**
   * 대여 처리
   *
   * @param dueDate 반납 예정일
   */
  public void loan(LocalDate dueDate) {
    if (!isLoanable()) {
      throw new IllegalStateException(
          String.format("대여 불가능한 상태입니다. 현재 상태: %s, 대여 가능 부수: %d",
              status.getDescription(), availableCopies));
    }

    this.availableCopies--;
    this.dueDate = dueDate;
    this.status = determineStatus();
    this.updatedAt = LocalDateTime.now();
  }

  /**
   * 반납 처리
   */
  public void returnBook() {
    if (this.availableCopies >= this.totalCopies) {
      throw new IllegalStateException("반납할 대여 중인 도서가 없습니다.");
    }

    this.availableCopies++;
    this.dueDate = null;
    this.status = determineStatus();
    this.updatedAt = LocalDateTime.now();
  }

  /**
   * 예약 처리
   */
  public void reserve() {
    if (this.status == LoanStatus.RESERVED) {
      throw new IllegalStateException("이미 예약된 도서입니다.");
    }

    this.status = LoanStatus.RESERVED;
    this.updatedAt = LocalDateTime.now();
  }

  /**
   * 예약 취소
   */
  public void cancelReservation() {
    if (this.status != LoanStatus.RESERVED) {
      throw new IllegalStateException("예약되지 않은 도서입니다.");
    }

    this.status = determineStatus();
    this.updatedAt = LocalDateTime.now();
  }

  /**
   * 소장 부수 업데이트
   */
  public void updateCopies(Integer totalCopies, Integer availableCopies) {
    validateCopies(totalCopies);
    validateCopies(availableCopies);

    if (availableCopies > totalCopies) {
      throw new IllegalArgumentException("대여 가능 부수가 총 소장 부수보다 많을 수 없습니다.");
    }

    this.totalCopies = totalCopies;
    this.availableCopies = availableCopies;
    this.status = determineStatus();
    this.updatedAt = LocalDateTime.now();
  }

  /**
   * 현재 상태에 따라 LoanStatus 결정
   */
  private LoanStatus determineStatus() {
    if (this.status == LoanStatus.RESERVED) {
      return LoanStatus.RESERVED;
    }

    if (availableCopies > 0) {
      return LoanStatus.AVAILABLE;
    } else {
      return LoanStatus.ON_LOAN;
    }
  }

  /**
   * 대여 가능 여부 확인
   */
  public boolean isLoanable() {
    return status == LoanStatus.AVAILABLE && availableCopies > 0;
  }

  /**
   * 반납 예정일이 지났는지 확인
   */
  public boolean isOverdue() {
    return dueDate != null && dueDate.isBefore(LocalDate.now());
  }

  /**
   * 반납 예정일이 임박했는지 확인 (D-3 이내)
   */
  public boolean isDueSoon() {
    if (dueDate == null) {
      return false;
    }

    LocalDate threeDaysLater = LocalDate.now().plusDays(3);
    return dueDate.isBefore(threeDaysLater) && !dueDate.isBefore(LocalDate.now());
  }

  /**
   * 대여율 계산 (%)
   */
  public double getLoanRate() {
    if (totalCopies == 0) {
      return 0.0;
    }

    int loanedCopies = totalCopies - availableCopies;
    return (double) loanedCopies / totalCopies * 100;
  }

  /**
   * 특정 도서관의 특정 도서인지 확인
   */
  public boolean belongsTo(Library library, Book book) {
    return this.library.equals(library) && this.book.equals(book);
  }

  @PreUpdate
  protected void onUpdate() {
    this.updatedAt = LocalDateTime.now();
  }

  @Override
  public String toString() {
    return String.format("LibraryBook[id=%d, library=%s, book=%s, status=%s, available=%d/%d]",
        id, library != null ? library.getName() : "null",
        book != null ? book.getTitle() : "null",
        status, availableCopies, totalCopies);
    }
}
