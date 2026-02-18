package com.example.demo.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;

@Configuration
@EnableCaching     // Used for Automatic caching only
public class RedisConfig {


    // Used for Manual Caching
    @Bean
    public RedisTemplate<String, Object> redisTemplate(
            RedisConnectionFactory redisConnectionFactory){

        RedisTemplate<String, Object> redisTemplate = new RedisTemplate<>();

        redisTemplate.setConnectionFactory(redisConnectionFactory);

        redisTemplate.setKeySerializer(new StringRedisSerializer());

        RedisSerializer<Object> jsonSerializer = RedisSerializer.json();

        redisTemplate.setValueSerializer(jsonSerializer);

        return redisTemplate;
    }




    // used for automatic caching  (@Cacheable)
    @Bean
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {

        // Step 1: Create JSON serializer for values
        RedisSerializer<Object> jsonSerializer = RedisSerializer.json();

        // Step 2: Create Redis cache configuration
        RedisCacheConfiguration config =
                RedisCacheConfiguration.defaultCacheConfig()

                        // Step 3: Set TTL (Time To Live)
                        .entryTtl(Duration.ofMinutes(10))

                        // Step 4: Set key serializer
                        .serializeKeysWith(
                                RedisSerializationContext.SerializationPair
                                        .fromSerializer(new StringRedisSerializer())
                        )

                        // Step 5: Set value serializer
                        .serializeValuesWith(
                                RedisSerializationContext.SerializationPair
                                        .fromSerializer(jsonSerializer)
                        );

        // Step 6: Create and return CacheManager
        return RedisCacheManager
                .builder(connectionFactory)
                .cacheDefaults(config)
                .build();
    }
}
