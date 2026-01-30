package com.library.infrastructure.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.time.Duration;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Redis 캐싱 설정
 *
 * <p>Spring Cache Abstraction과 RedisTemplate을 설정합니다.
 * - 도서 검색 결과: TTL 1시간
 * - 도서관 목록: TTL 24시간
 * - 서점 가격 정보: TTL 6시간
 */
@Configuration
@EnableCaching
public class RedisCacheConfig {

  /**
   * CacheManager 설정
   *
   * <p>@Cacheable 어노테이션 사용 시 적용되는 기본 캐시 매니저
   */
  @Bean
  public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
    // Jackson ObjectMapper 설정 (LocalDateTime 등 Java 8 타입 지원)
    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.registerModule(new JavaTimeModule());
    objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    // Redis 직렬화 설정
    GenericJackson2JsonRedisSerializer serializer =
        new GenericJackson2JsonRedisSerializer(objectMapper);

    // 기본 캐시 설정 (TTL 1시간)
    RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
        .entryTtl(Duration.ofHours(1))
        .serializeKeysWith(
            RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
        .serializeValuesWith(
            RedisSerializationContext.SerializationPair.fromSerializer(serializer))
        .disableCachingNullValues();

    return RedisCacheManager.builder(connectionFactory)
        .cacheDefaults(defaultConfig)
        // 캐시별 개별 TTL 설정
        .withCacheConfiguration("bookSearch",
            defaultConfig.entryTtl(Duration.ofHours(1)))
        .withCacheConfiguration("libraryList",
            defaultConfig.entryTtl(Duration.ofHours(24)))
        .withCacheConfiguration("bookstorePrice",
            defaultConfig.entryTtl(Duration.ofHours(6)))
        .build();
  }

  /**
   * RedisTemplate 설정
   *
   * <p>수동으로 Redis에 데이터를 저장/조회할 때 사용
   */
  @Bean
  public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
    RedisTemplate<String, Object> template = new RedisTemplate<>();
    template.setConnectionFactory(connectionFactory);

    // Jackson ObjectMapper 설정
    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.registerModule(new JavaTimeModule());
    objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    GenericJackson2JsonRedisSerializer serializer =
        new GenericJackson2JsonRedisSerializer(objectMapper);

    // Key: String, Value: JSON
    template.setKeySerializer(new StringRedisSerializer());
    template.setValueSerializer(serializer);
    template.setHashKeySerializer(new StringRedisSerializer());
    template.setHashValueSerializer(serializer);

    template.afterPropertiesSet();
    return template;
  }
}
