package com.library.domain.entity;

/**
 * 도서 대여 상태 Enum - AVAILABLE: 대여 가능 - ON_LOAN: 대여 중 - RESERVED: 예약됨
 */
public enum LoanStatus {

  /**
   * 대여 가능
   */
  AVAILABLE("대여 가능"),

  /**
   * 대여 중
   */
  ON_LOAN("대여 중"),

  /**
   * 예약됨
   */
  RESERVED("예약됨");

  private final String description;

  LoanStatus(String description) {
    this.description = description;
  }

  public String getDescription() {
    return description;
  }

  /**
   * 대여 가능한 상태인지 확인
   */
  public boolean isAvailable() {
    return this == AVAILABLE;
  }

  /**
   * 대여 중인 상태인지 확인
   */
  public boolean isOnLoan() {
    return this == ON_LOAN;
  }

  /**
   * 예약된 상태인지 확인
   */
  public boolean isReserved() {
    return this == RESERVED;
  }
}
