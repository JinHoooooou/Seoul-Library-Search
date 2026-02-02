package com.library.domain.vo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 도서 제목 Value Object - 필수값 - 최대 500자 - 불변 객체
 */
@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode
public class Title implements Serializable {

  public static final int MAX_LENGTH = 500;

  @Column(name = "title", length = MAX_LENGTH, nullable = false)
  private String value;

  private Title(String value) {
    this.value = value;
  }

  /**
   * Title 생성 팩토리 메서드
   *
   * @param value 제목 문자열
   * @return Title 객체
   * @throws IllegalArgumentException 제목이 유효하지 않은 경우
   */
  public static Title of(String value) {
    validate(value);
    return new Title(value.trim());
  }

  /**
   * 제목 유효성 검증
   */
  private static void validate(String value) {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException("도서 제목은 필수값입니다.");
    }

    if (value.trim().length() > MAX_LENGTH) {
      throw new IllegalArgumentException(
          String.format("도서 제목은 최대 %d자까지 입력 가능합니다. 입력값 길이: %d",
              MAX_LENGTH, value.trim().length()));
    }
  }

  /**
   * 제목이 특정 키워드를 포함하는지 확인
   */
  public boolean contains(String keyword) {
    return value != null && value.toLowerCase().contains(keyword.toLowerCase());
  }

  /**
   * 제목이 특정 키워드로 시작하는지 확인
   */
  public boolean startsWith(String prefix) {
    return value != null && value.toLowerCase().startsWith(prefix.toLowerCase());
  }

  @Override
  public String toString() {
    return value;
  }
}
