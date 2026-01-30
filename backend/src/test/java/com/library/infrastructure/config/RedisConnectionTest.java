package com.library.infrastructure.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.test.context.TestPropertySource;

/**
 * Redis 연결 통합 테스트
 *
 * <p>로컬 Redis(docker-compose)와 연동 테스트
 * <p>테스트 실행 전 `docker-compose up -d` 필요
 */
@SpringBootTest
@TestPropertySource(properties = {
    "spring.data.redis.host=localhost",
    "spring.data.redis.port=6379"
})
class RedisConnectionTest {

  @Autowired
  private RedisTemplate<String, Object> redisTemplate;

  @Test
  void shouldConnectToRedisAndStoreData() {
    // given
    String key = "test:key";
    String value = "test-value";

    // when
    redisTemplate.opsForValue().set(key, value);
    Object retrieved = redisTemplate.opsForValue().get(key);

    // then
    assertThat(retrieved).isEqualTo(value);

    // cleanup
    redisTemplate.delete(key);
  }
}
