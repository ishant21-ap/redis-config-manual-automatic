# Redis in Spring Boot – Complete Production Guide (Manual + Automatic Caching)

This document is a complete reference guide and notes for using Redis in any Spring Boot project.

This file explains everything in simple language, including:

- What Redis is
- Why Redis is used
- How Redis works internally
- Redis architecture
- Project setup
- Manual caching using RedisTemplate
- Automatic caching using @Cacheable
- Complete RedisConfig explanation (line-by-line)
- Difference between manual and automatic caching
- Production best practices
- Interview questions

This guide can be reused for any project.

---

# 1. What is Redis?

Redis stands for:

Remote Dictionary Server

Redis is an **in-memory key-value database**.

It stores data in RAM instead of disk.

Because RAM is very fast, Redis is extremely fast.

Normal database uses disk (slow)
Redis uses RAM (fast)

---

Example:

```
Key             Value
product::1      {id:1,name:"Laptop",price:50000}
otp:123         4567
user:5          {id:5,name:"John"}
```

Redis stores data in:

```
Key → Value format
```

---

# 2. Why Redis is used?

Redis is used to improve performance.

Without Redis:

```
Client → Spring Boot → Database → Response
```

With Redis:

```
First request:
Client → Spring Boot → Database → Redis → Response

Second request:
Client → Spring Boot → Redis → Response
```

Database is not called second time.

This reduces database load.

---

# 3. Redis Architecture

```
Application
    ↓
Redis
    ↓
Memory (RAM)
```

Redis stores data in RAM.

---

# 4. Redis in Spring Boot – Two Ways

Redis can be used in two ways:

1. Manual caching (RedisTemplate)
2. Automatic caching (@Cacheable)

---

# 5. Manual Caching (RedisTemplate)

Manual caching means YOU control Redis.

Example:

```java
public Product getProductManual(Long id) {

    String key = "manual:product:" + id;

    Product cachedProduct =
        (Product) redisTemplate.opsForValue().get(key);

    if(cachedProduct != null){
        return cachedProduct;
    }

    Product product =
        productRepository.findById(id).orElseThrow();

    redisTemplate.opsForValue().set(key, product);

    return product;
}
```

---

Explanation line by line:

Line:

```
String key = "manual:product:" + id;
```

Creates Redis key.

Example:

```
manual:product:1
```

---

Line:

```
redisTemplate.opsForValue().get(key);
```

Gets value from Redis.

---

Line:

```
if(cachedProduct != null)
```

Checks if Redis has value.

---

Line:

```
productRepository.findById(id)
```

Fetches from database.

---

Line:

```
redisTemplate.opsForValue().set(key, product);
```

Stores value in Redis.

---

Manual caching flow:

```
Check Redis
If exists → return
If not → fetch DB → save Redis → return
```

---

Advantages:

Full control  
Custom logic possible  

Disadvantages:

More code  
Manual handling  

---

# 6. Automatic Caching (@Cacheable)

Automatic caching means Spring handles Redis automatically.

Example:

```java
@Cacheable(value="product", key="#id")
public Product getProduct(Long id){

    return productRepository.findById(id).orElseThrow();
}
```

Spring automatically:

```
Check Redis
If exists → return
If not → fetch DB → store Redis → return
```

---

# 7. Cache Update (@CachePut)

```java
@CachePut(value="product", key="#id")
public Product update(Long id, Product product){

    return productRepository.save(product);
}
```

Updates Redis automatically.

---

# 8. Cache Delete (@CacheEvict)

```java
@CacheEvict(value="product", key="#id")
public void delete(Long id){

    productRepository.deleteById(id);
}
```

Deletes Redis cache.

---

# 9. RedisConfig – Most Important Class

Production RedisConfig:

```java
@Configuration
@EnableCaching
public class RedisConfig {

    @Bean
    public CacheManager cacheManager(
            RedisConnectionFactory connectionFactory){

        RedisSerializer<Object> jsonSerializer =
                RedisSerializer.json();

        RedisCacheConfiguration config =
                RedisCacheConfiguration.defaultCacheConfig()

                        .entryTtl(Duration.ofMinutes(10))

                        .serializeKeysWith(
                                RedisSerializationContext
                                .SerializationPair
                                .fromSerializer(
                                new StringRedisSerializer())
                        )

                        .serializeValuesWith(
                                RedisSerializationContext
                                .SerializationPair
                                .fromSerializer(jsonSerializer)
                        );

        return RedisCacheManager
                .builder(connectionFactory)
                .cacheDefaults(config)
                .build();
    }
}
```

---

# 10. RedisConfig Line-by-Line Explanation

Line:

```
@Configuration
```

Marks this class as configuration class.

Spring loads it automatically.

---

Line:

```
@EnableCaching
```

Enables caching annotations.

Without this caching will not work.

---

Line:

```
@Bean
```

Creates object managed by Spring.

---

Line:

```
CacheManager cacheManager(...)
```

CacheManager manages cache.

It tells Spring:

```
Use Redis for caching
```

---

Line:

```
RedisSerializer<Object> jsonSerializer =
RedisSerializer.json();
```

Creates JSON serializer.

Converts Java object → JSON → Redis.

---

Line:

```
RedisCacheConfiguration.defaultCacheConfig()
```

Creates default configuration.

---

Line:

```
.entryTtl(Duration.ofMinutes(10))
```

TTL means expiration time.

Cache expires after 10 minutes.

---

Line:

```
.serializeKeysWith(...)
```

Defines key format.

Uses String serializer.

Example:

```
product::1
```

---

Line:

```
.serializeValuesWith(...)
```

Defines value format.

Uses JSON serializer.

---

Line:

```
RedisCacheManager.builder(connectionFactory)
```

Creates Redis cache manager.

---

Line:

```
.cacheDefaults(config)
```

Applies configuration.

---

Line:

```
.build()
```

Creates CacheManager.

---

# 11. Redis Key Structure

Automatic caching:

```
product::1
```

Manual caching:

```
manual:product:1
```

---

# 12. TTL (Time To Live)

TTL means expiration time.

Example:

```
.entryTtl(Duration.ofMinutes(10))
```

Cache expires automatically.

---

# 13. Internal Flow of @Cacheable

```
Controller
 ↓
Service (@Cacheable)
 ↓
CacheManager
 ↓
Redis
 ↓
Database (if needed)
```

---

# 14. When to Use Manual Caching

Use for:

OTP  
Session  
Token storage  
Rate limiting  

---

# 15. When to Use Automatic Caching

Use for:

Product  
Category  
ERP data  
Database caching  

---

# 16. Difference Between Manual and Automatic

Manual caching:

You write Redis logic.

Automatic caching:

Spring handles Redis.

---

# 17. Production Best Practice

Use BOTH:

Automatic caching:

```
Product
Category
Brand
```

Manual caching:

```
OTP
Session
Token blacklist
```

---

# 18. Advantages of Redis

Very fast  
Improves performance  
Reduces database load  
Supports TTL  

---

# 19. Interview Questions

Question:

Why Redis is used?

Answer:

Redis is used to cache frequently accessed data in memory to improve performance.

---

Question:

Difference between RedisTemplate and @Cacheable?

Answer:

RedisTemplate provides manual control, while @Cacheable provides automatic caching.

---

# 20. Conclusion

Redis improves performance.

Use automatic caching for database caching.

Use manual caching for custom logic like OTP and session.

This configuration is production-ready.
