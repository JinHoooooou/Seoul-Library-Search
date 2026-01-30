package com.library.infrastructure.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.core.RedisTemplate;

/**
 * Redis 캐시 설정 테스트
 *
 * <p>Redis 연결 및 CacheManager, RedisTemplate Bean 생성 확인
 */
@SpringBootTest
class RedisCacheConfigTest {

  @Autowired(required = false)
  private CacheManager cacheManager;

  @Autowired(required = false)
  private RedisTemplate<String, Object> redisTemplate;

  @Test
  void cacheManagerBeanShouldBeCreated() {
    assertThat(cacheManager).isNotNull();
    assertThat(cacheManager.getCacheNames()).isNotEmpty();
  }

  @Test
  void redisTemplateBeanShouldBeCreated() {
    assertThat(redisTemplate).isNotNull();
  }
}
