package com.example.ecomm.config;

import com.example.ecomm.dtos.ProductDto;
import org.jspecify.annotations.Nullable;
import org.springframework.boot.cache.autoconfigure.RedisCacheManagerBuilderCustomizer;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.cache.interceptor.LoggingCacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;

import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;

// @EnableCaching turns on @Cacheable and @CacheEvict
@EnableCaching
@Configuration
public class CacheConfig implements CachingConfigurer {

    // The "product" cache: readable JSON (not Java bytes), the key starts with "shopnest:",
    // kept for 10 minutes plus 0 to 59 random seconds, so that keys saved together do not expire together
    @Bean
    public RedisCacheManagerBuilderCustomizer productCache() {
        return builder -> builder.withCacheConfiguration("product",
                RedisCacheConfiguration.defaultCacheConfig()
                        .prefixCacheNameWith("shopnest:")
                        .entryTtl((key, value) -> Duration.ofMinutes(10).plusSeconds(ThreadLocalRandom.current().nextInt(60)))
                        .serializeValuesWith(SerializationPair.fromSerializer(
                                new JacksonJsonRedisSerializer<>(ProductDto.class))));
    }

    @Override
    public @Nullable CacheErrorHandler errorHandler() {
       return new LoggingCacheErrorHandler();
    }
}
