package com.library.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "libraries")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Library {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "library_id")
  private Integer id;

  @Column(nullable = false)
  private String name;

  @Column(columnDefinition = "TEXT")
  private String address;

  @Column(length = 20)
  private String phone;

  @Column(precision = 10, scale = 8)
  private BigDecimal latitude;

  @Column(precision = 11, scale = 8)
  private BigDecimal longitude;

  @Column(name = "operating_hours", columnDefinition = "TEXT")
  private String operatingHours;

  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @Column(name = "updated_at", nullable = false)
  private LocalDateTime updatedAt;

  @Builder
  public Library(String name, String address, String phone,
      BigDecimal latitude, BigDecimal longitude, String operatingHours) {
    this.name = name;
    this.address = address;
    this.phone = phone;
    this.latitude = latitude;
    this.longitude = longitude;
    this.operatingHours = operatingHours;
    this.createdAt = LocalDateTime.now();
    this.updatedAt = LocalDateTime.now();
  }

  @PreUpdate
  protected void onUpdate() {
    this.updatedAt = LocalDateTime.now();
  }
}
