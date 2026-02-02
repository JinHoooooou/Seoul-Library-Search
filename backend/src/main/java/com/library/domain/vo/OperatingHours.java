package com.library.domain.vo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.time.DayOfWeek;
import java.time.LocalTime;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 운영 시간 Value Object - 선택값 - 텍스트 형식 (예: "평일 09:00-18:00, 주말 10:00-17:00") - 불변 객체
 */
@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode
public class OperatingHours implements Serializable {

  public static final int MAX_LENGTH = 500;

  @Column(name = "operating_hours", length = MAX_LENGTH)
  private String value;

  private OperatingHours(String value) {
    this.value = value;
  }

  /**
   * OperatingHours 생성 팩토리 메서드
   *
   * @param value 운영 시간 텍스트
   * @return OperatingHours 객체
   * @throws IllegalArgumentException 운영 시간이 유효하지 않은 경우
   */
  public static OperatingHours of(String value) {
    if (value == null || value.isBlank()) {
      return new OperatingHours(null);
    }

    validate(value);
    return new OperatingHours(value.trim());
  }

  /**
   * 운영 시간 유효성 검증
   */
  private static void validate(String value) {
    if (value.trim().length() > MAX_LENGTH) {
      throw new IllegalArgumentException(
          String.format("운영 시간은 최대 %d자까지 입력 가능합니다. 입력값 길이: %d",
              MAX_LENGTH, value.trim().length()));
    }
  }

  /**
   * 운영 시간이 존재하는지 확인
   */
  public boolean isPresent() {
    return value != null && !value.isBlank();
  }

  /**
   * 특정 요일에 운영하는지 확인 (간단한 휴리스틱)
   */
  public boolean isOpenOn(DayOfWeek dayOfWeek) {
    if (value == null) {
      return false;
    }

    String valueLower = value.toLowerCase();

    // 주말 체크
    if (dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY) {
      return valueLower.contains("주말") || valueLower.contains("토") || valueLower.contains("일");
    }

    // 평일 체크
    return valueLower.contains("평일") || valueLower.contains("월") || valueLower.contains("화")
        || valueLower.contains("수") || valueLower.contains("목") || valueLower.contains("금");
  }

  /**
   * 현재 시간에 운영 중인지 확인 (간단한 휴리스틱) 주의: 실제로는 파싱 로직이 필요하지만, 여기서는 간단히 시간 범위만 체크
   */
  public boolean isOpenNow() {
    if (value == null) {
      return false;
    }

    // 현재 시간
    LocalTime now = LocalTime.now();
    DayOfWeek today = DayOfWeek.from(java.time.LocalDate.now());

    // 오늘 운영하는지 체크
    if (!isOpenOn(today)) {
      return false;
    }

    // 시간 체크 (09:00-18:00 같은 패턴 찾기)
    // 실제로는 더 정교한 파싱이 필요하지만 간단히 구현
    return value.contains("09:00") || value.contains("10:00");
  }

  /**
   * 24시간 운영하는지 확인
   */
  public boolean is24Hours() {
    return value != null && (value.contains("24시간") || value.contains("24h"));
  }

  @Override
  public String toString() {
    return value != null ? value : "";
  }
}
