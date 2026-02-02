package com.library.domain.vo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 주소 Value Object - 선택값 - 최대 500자 - 불변 객체
 */
@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode
public class Address implements Serializable {

  public static final int MAX_LENGTH = 500;

  @Column(name = "address", length = MAX_LENGTH)
  private String value;

  private Address(String value) {
    this.value = value;
  }

  /**
   * Address 생성 팩토리 메서드
   *
   * @param value 주소
   * @return Address 객체
   * @throws IllegalArgumentException 주소가 유효하지 않은 경우
   */
  public static Address of(String value) {
    if (value == null || value.isBlank()) {
      return new Address(null);
    }

    validate(value);
    return new Address(value.trim());
  }

  /**
   * 주소 유효성 검증
   */
  private static void validate(String value) {
    if (value.trim().length() > MAX_LENGTH) {
      throw new IllegalArgumentException(
          String.format("주소는 최대 %d자까지 입력 가능합니다. 입력값 길이: %d",
              MAX_LENGTH, value.trim().length()));
    }
  }

  /**
   * 주소가 존재하는지 확인
   */
  public boolean isPresent() {
    return value != null && !value.isBlank();
  }

  /**
   * 주소에 특정 키워드가 포함되는지 확인
   */
  public boolean contains(String keyword) {
    return value != null && value.toLowerCase().contains(keyword.toLowerCase());
  }

  /**
   * 특정 구(district)에 속하는지 확인 예: "서울특별시 강남구" → contains("강남구") = true
   */
  public boolean isInDistrict(String district) {
    return contains(district);
  }

  /**
   * 도로명 주소인지 확인 (간단한 휴리스틱)
   */
  public boolean isRoadAddress() {
    return value != null && (value.contains("로") || value.contains("길"));
  }

  @Override
  public String toString() {
    return value != null ? value : "";
  }
}
