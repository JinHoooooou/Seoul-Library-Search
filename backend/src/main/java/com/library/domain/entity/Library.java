package com.library.domain.entity;

import com.library.domain.vo.Address;
import com.library.domain.vo.Location;
import com.library.domain.vo.OperatingHours;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 도서관 엔티티 - Value Object 패턴 적용 (Location, Address, OperatingHours) - 불변성 보장을 위한 protected 생성자 - 비즈니스 로직 포함
 */
@Entity
@Table(name = "libraries", indexes = {
    @Index(name = "idx_library_name", columnList = "name"),
    @Index(name = "idx_library_location", columnList = "latitude, longitude")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Library {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "library_id")
    private Integer id;

    @Column(nullable = false, length = 200)
    private String name;

    @Embedded
    private Address address;

    @Column(name = "phone", length = 20)
    private String phone;

    @Embedded
    private Location location;

    @Embedded
    private OperatingHours operatingHours;

    @Column(name = "district", length = 50)
    private String district;

    @Column(name = "website", length = 500)
    private String website;

    @Column(name = "closed_days", length = 200)
    private String closedDays;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Library 생성자
     * - Value Object를 통한 유효성 검증 보장
     */
    private Library(String name, Address address, String phone, Location location,
        OperatingHours operatingHours, String district, String website, String closedDays) {
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.location = location;
        this.operatingHours = operatingHours;
        this.district = district;
        this.website = website;
        this.closedDays = closedDays;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Library 생성 팩토리 메서드
     */
    public static Library create(String name, String address, String phone,
        BigDecimal latitude, BigDecimal longitude,
        String operatingHours, String district, String website, String closedDays) {
        validateName(name);

        return new Library(
            name,
            Address.of(address),
            phone,
            Location.of(latitude, longitude),
            OperatingHours.of(operatingHours),
            district,
            website,
            closedDays
        );
    }

    /**
     * Library 생성 팩토리 메서드 (간편 버전)
     */
    public static Library create(String name, BigDecimal latitude, BigDecimal longitude) {
        return create(name, null, null, latitude, longitude, null, null, null, null);
    }

    /**
     * 도서관명 유효성 검증
     */
    private static void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("도서관명은 필수값입니다.");
        }

        if (name.trim().length() > 200) {
            throw new IllegalArgumentException(
                String.format("도서관명은 최대 200자까지 입력 가능합니다. 입력값 길이: %d",
                    name.trim().length()));
        }
    }

    /**
     * 도서관 정보 업데이트
     */
    public void update(String name, String address, String phone, String operatingHours,
        String district, String website, String closedDays) {
        if (name != null) {
            validateName(name);
            this.name = name.trim();
        }
        if (address != null) {
            this.address = Address.of(address);
        }
        this.phone = phone;
        if (operatingHours != null) {
            this.operatingHours = OperatingHours.of(operatingHours);
        }
        this.district = district;
        this.website = website;
        this.closedDays = closedDays;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 위치 정보 업데이트
     */
    public void updateLocation(BigDecimal latitude, BigDecimal longitude) {
        this.location = Location.of(latitude, longitude);
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 다른 도서관과의 거리 계산 (km)
     */
    public double distanceFrom(Library other) {
        if (other == null) {
            throw new IllegalArgumentException("비교 대상 도서관은 null일 수 없습니다.");
        }

        if (this.location == null || other.location == null) {
            throw new IllegalStateException("위치 정보가 없는 도서관입니다.");
        }

        return this.location.distanceFrom(other.location);
    }

    /**
     * 특정 위치로부터의 거리 계산 (km)
     */
    public double distanceFromLocation(BigDecimal latitude, BigDecimal longitude) {
        if (this.location == null) {
            throw new IllegalStateException("도서관의 위치 정보가 없습니다.");
        }

        Location targetLocation = Location.of(latitude, longitude);
        return this.location.distanceFrom(targetLocation);
    }

    /**
     * 특정 반경 내에 있는지 확인
     */
    public boolean isWithinRadius(BigDecimal latitude, BigDecimal longitude, double radiusKm) {
        if (this.location == null) {
            return false;
        }

        Location targetLocation = Location.of(latitude, longitude);
        return this.location.isWithinRadius(targetLocation, radiusKm);
    }

    /**
     * 특정 구(district)에 속하는지 확인
     */
    public boolean isInDistrict(String district) {
        if (this.district != null && this.district.equalsIgnoreCase(district)) {
            return true;
        }

        return this.address != null && this.address.isInDistrict(district);
    }

    /**
     * 도서관명에 키워드가 포함되는지 확인
     */
    public boolean nameContains(String keyword) {
        return name != null && name.toLowerCase().contains(keyword.toLowerCase());
    }

    /**
     * 현재 운영 중인지 확인
     */
    public boolean isOpenNow() {
        return operatingHours != null && operatingHours.isOpenNow();
    }

    /**
     * 24시간 운영하는지 확인
     */
    public boolean is24Hours() {
        return operatingHours != null && operatingHours.is24Hours();
    }

    /**
     * 위치 정보가 있는지 확인
     */
    public boolean hasLocation() {
        return location != null && location.isPresent();
    }

    /**
     * 주소 정보가 있는지 확인
     */
    public boolean hasAddress() {
        return address != null && address.isPresent();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return String.format("Library[id=%d, name=%s, district=%s]",
            id, name, district);
    }
}
