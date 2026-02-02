package com.library.domain.vo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * ISBN (International Standard Book Number) Value Object - ISBN-10 (10자리) 또는 ISBN-13 (13자리) 형식 - 불변 객체
 */
@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode
public class ISBN implements Serializable {

  @Column(name = "isbn", length = 13, unique = true)
  private String value;

  private ISBN(String value) {
    this.value = value;
  }

  /**
   * ISBN 생성 팩토리 메서드
   *
   * @param value ISBN 문자열 (10자리 또는 13자리)
   * @return ISBN 객체
   * @throws IllegalArgumentException ISBN 형식이 유효하지 않은 경우
   */
  public static ISBN of(String value) {
    validateIsbn(value);
    return new ISBN(normalize(value));
  }

  /**
   * ISBN 유효성 검증
   */
  private static void validateIsbn(String value) {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException("ISBN은 필수값입니다.");
    }

    String normalized = normalize(value);

    if (normalized.length() != 10 && normalized.length() != 13) {
      throw new IllegalArgumentException(
          "ISBN은 10자리 또는 13자리여야 합니다. 입력값: " + value);
    }

    if (!normalized.matches("^[0-9X]+$")) {
      throw new IllegalArgumentException(
          "ISBN은 숫자만 포함해야 합니다 (ISBN-10의 경우 마지막 자리 X 가능). 입력값: " + value);
    }
  }

  /**
   * ISBN 정규화 (하이픈 제거, 대문자 변환)
   */
  private static String normalize(String value) {
    return value.replaceAll("-", "").trim().toUpperCase();
  }

  /**
   * ISBN-13 형식인지 확인
   */
  public boolean isIsbn13() {
    return value != null && value.length() == 13;
  }

  /**
   * ISBN-10 형식인지 확인
   */
  public boolean isIsbn10() {
    return value != null && value.length() == 10;
  }

  /**
   * 하이픈이 포함된 형식으로 변환 ISBN-13: 978-0-306-40615-7 ISBN-10: 0-306-40615-2
   */
  public String toFormattedString() {
    if (value == null) {
      return null;
    }

    if (isIsbn13()) {
      // 978-0-306-40615-7
      return String.format("%s-%s-%s-%s-%s",
          value.substring(0, 3),
          value.substring(3, 4),
          value.substring(4, 7),
          value.substring(7, 12),
          value.substring(12, 13));
    } else if (isIsbn10()) {
      // 0-306-40615-2
      return String.format("%s-%s-%s-%s",
          value.substring(0, 1),
          value.substring(1, 4),
          value.substring(4, 9),
          value.substring(9, 10));
    }

    return value;
  }

  @Override
  public String toString() {
    return value;
  }
}
