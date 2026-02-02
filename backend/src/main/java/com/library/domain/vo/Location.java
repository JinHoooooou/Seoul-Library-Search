package com.library.domain.vo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.math.BigDecimal;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 위치 정보 Value Object - 위도(Latitude), 경도(Longitude) - 유효 범위: 위도 -90~90, 경도 -180~180 - 불변 객체
 */
@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode
public class Location implements Serializable {

  private static final BigDecimal MIN_LATITUDE = new BigDecimal("-90");
  private static final BigDecimal MAX_LATITUDE = new BigDecimal("90");
  private static final BigDecimal MIN_LONGITUDE = new BigDecimal("-180");
  private static final BigDecimal MAX_LONGITUDE = new BigDecimal("180");

  @Column(name = "latitude", precision = 10, scale = 8)
  private BigDecimal latitude;

  @Column(name = "longitude", precision = 11, scale = 8)
  private BigDecimal longitude;

  private Location(BigDecimal latitude, BigDecimal longitude) {
    this.latitude = latitude;
    this.longitude = longitude;
  }

  /**
   * Location 생성 팩토리 메서드
   *
   * @param latitude  위도 (-90 ~ 90)
   * @param longitude 경도 (-180 ~ 180)
   * @return Location 객체
   * @throws IllegalArgumentException 위도/경도가 유효하지 않은 경우
   */
  public static Location of(BigDecimal latitude, BigDecimal longitude) {
    validate(latitude, longitude);
    return new Location(latitude, longitude);
  }

  /**
   * Location 생성 팩토리 메서드 (double 타입)
   */
  public static Location of(double latitude, double longitude) {
    return of(BigDecimal.valueOf(latitude), BigDecimal.valueOf(longitude));
  }

  /**
   * 위도/경도 유효성 검증
   */
  private static void validate(BigDecimal latitude, BigDecimal longitude) {
    if (latitude == null || longitude == null) {
      throw new IllegalArgumentException("위도와 경도는 필수값입니다.");
    }

    if (latitude.compareTo(MIN_LATITUDE) < 0 || latitude.compareTo(MAX_LATITUDE) > 0) {
      throw new IllegalArgumentException(
          String.format("위도는 %s ~ %s 범위여야 합니다. 입력값: %s",
              MIN_LATITUDE, MAX_LATITUDE, latitude));
    }

    if (longitude.compareTo(MIN_LONGITUDE) < 0 || longitude.compareTo(MAX_LONGITUDE) > 0) {
      throw new IllegalArgumentException(
          String.format("경도는 %s ~ %s 범위여야 합니다. 입력값: %s",
              MIN_LONGITUDE, MAX_LONGITUDE, longitude));
    }
  }

  /**
   * 다른 위치와의 거리 계산 (Haversine 공식)
   *
   * @param other 비교할 위치
   * @return 거리 (km)
   */
  public double distanceFrom(Location other) {
    if (other == null) {
      throw new IllegalArgumentException("비교 대상 위치는 null일 수 없습니다.");
    }

    final int EARTH_RADIUS_KM = 6371;

    double lat1 = Math.toRadians(this.latitude.doubleValue());
    double lat2 = Math.toRadians(other.latitude.doubleValue());
    double lon1 = Math.toRadians(this.longitude.doubleValue());
    double lon2 = Math.toRadians(other.longitude.doubleValue());

    double dLat = lat2 - lat1;
    double dLon = lon2 - lon1;

    double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
        + Math.cos(lat1) * Math.cos(lat2)
        * Math.sin(dLon / 2) * Math.sin(dLon / 2);

    double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

    return EARTH_RADIUS_KM * c;
  }

  /**
   * 특정 반경 내에 있는지 확인
   *
   * @param other    비교할 위치
   * @param radiusKm 반경 (km)
   * @return 반경 내에 있으면 true
   */
  public boolean isWithinRadius(Location other, double radiusKm) {
    return distanceFrom(other) <= radiusKm;
  }

  /**
   * 위치가 유효한지 확인 (null이 아닌지)
   */
  public boolean isPresent() {
    return latitude != null && longitude != null;
  }

  @Override
  public String toString() {
    return String.format("Location[lat=%s, lng=%s]", latitude, longitude);
  }
}
