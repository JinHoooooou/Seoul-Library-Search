package com.library.domain.vo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 출판사 Value Object - 선택값 - 최대 200자 - 불변 객체
 */
@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode
public class Publisher implements Serializable {

  public static final int MAX_LENGTH = 200;

  @Column(name = "publisher", length = MAX_LENGTH)
  private String value;

  private Publisher(String value) {
    this.value = value;
  }

  /**
   * Publisher 생성 팩토리 메서드
   *
   * @param value 출판사명
   * @return Publisher 객체
   * @throws IllegalArgumentException 출판사명이 유효하지 않은 경우
   */
  public static Publisher of(String value) {
    if (value == null || value.isBlank()) {
      return new Publisher(null);
    }

    validate(value);
    return new Publisher(value.trim());
  }

  /**
   * 출판사명 유효성 검증
   */
  private static void validate(String value) {
    if (value.trim().length() > MAX_LENGTH) {
      throw new IllegalArgumentException(
          String.format("출판사명은 최대 %d자까지 입력 가능합니다. 입력값 길이: %d",
              MAX_LENGTH, value.trim().length()));
    }
  }

  /**
   * 출판사명이 존재하는지 확인
   */
  public boolean isPresent() {
    return value != null && !value.isBlank();
  }

  /**
   * 출판사명이 특정 키워드를 포함하는지 확인
   */
  public boolean contains(String keyword) {
    return value != null && value.toLowerCase().contains(keyword.toLowerCase());
  }

  @Override
  public String toString() {
    return value != null ? value : "";
  }
}
