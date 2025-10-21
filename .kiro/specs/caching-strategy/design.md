# Caching Strategy Design Document

## Overview

This design document outlines a comprehensive two-level caching strategy for the Disaster Management System. The solution implements both first-level (L1) caching using Hibernate and in-memory caches, and second-level (L2) caching using Redis for distributed caching across application instances.

## Architecture

### High-Level Architecture

```mermaid
graph TB
    Client[Client Applications] --> LB[Load Balancer]
    LB --> App1[App Instance 1]
    LB --> App2[App Instance 2]
    LB --> App3[App Instance 3]
    
    App1 --> L1_1[L1 Cache<br/>Hibernate Session<br/>In-Memory]
    App2 --> L1_2[L1 Cache<br/>Hibernate Session<br/>In-Memory]
    App3 --> L1_3[L1 Cache<br/>Hibernate Session<br/>In-Memory]
    
    App1 --> L2[L2 Cache<br/>Redis Cluster]
    App2 --> L2
    App3 --> L2
    
    App1 --> DB[(MySQL Database)]
    App2 --> DB
    App3 --> DB
    
    L2 --> Redis1[(Redis Master)]
    L2 --> Redis2[(Redis Replica)]
```

### Cache Hierarchy

1. **L1 Cache (First Level)**
   - Hibernate Session Cache
   - Spring Cache (In-Memory)
   - JWT Token Cache
   - Request-scoped caches

2. **L2 Cache (Second Level)**
   - Redis Distributed Cache
   - Cross-session data sharing
   - Persistent cache storage

## Components and Interfaces

### 1. Cache Configuration Component

```java
@Configuration
@EnableCaching
public class CacheConfig {
    
    @Bean
    public CacheManager cacheManager() {
        RedisCacheManager.Builder builder = RedisCacheManager
            .RedisCacheManagerBuilder
            .fromConnectionFactory(redisConnectionFactory())
            .cacheDefaults(cacheConfiguration());
        return builder.build();
    }
    
    @Bean
    public RedisConnectionFactory redisConnectionFactory() {
        LettuceConnectionFactory factory = new LettuceConnectionFactory(
            new RedisStandaloneConfiguration(redisHost, redisPort));
        return factory;
    }
}
```

### 2. Cache Service Interface

```java
public interface CacheService {
    <T> T get(String key, Class<T> type);
    void put(String key, Object value, Duration ttl);
    void evict(String key);
    void evictPattern(String pattern);
    boolean exists(String key);
    void clear(String cacheName);
}
```

### 3. Cache Key Generator

```java
@Component
public class CacheKeyGenerator {
    
    public String generateUserKey(Long userId) {
        return "user:profile:" + userId;
    }
    
    public String generateAuthKey(String token) {
        return "auth:token:" + DigestUtils.md5Hex(token);
    }
    
    public String generateVerificationKey(Long userId, String type) {
        return "verification:" + type + ":" + userId;
    }
}
```

### 4. Cache Aspect for Automatic Caching

```java
@Aspect
@Component
public class CacheAspect {
    
    @Around("@annotation(Cacheable)")
    public Object cacheMethod(ProceedingJoinPoint joinPoint, Cacheable cacheable) {
        // Implement caching logic with fallback
    }
    
    @AfterReturning("@annotation(CacheEvict)")
    public void evictCache(JoinPoint joinPoint, CacheEvict cacheEvict) {
        // Implement cache eviction logic
    }
}
```

## Data Models

### Cache Entry Model

```java
@Data
public class CacheEntry<T> {
    private String key;
    private T value;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private Set<String> tags;
    private String version;
}
```

### Cache Configuration Model

```java
@Data
@ConfigurationProperties(prefix = "app.cache")
public class CacheProperties {
    private Redis redis = new Redis();
    private L1 l1 = new L1();
    private Map<String, CacheConfig> configs = new HashMap<>();
    
    @Data
    public static class Redis {
        private String host = "localhost";
        private int port = 6379;
        private String password;
        private int database = 0;
        private Duration defaultTtl = Duration.ofMinutes(30);
    }
    
    @Data
    public static class L1 {
        private int maxSize = 1000;
        private Duration expireAfterWrite = Duration.ofMinutes(10);
        private Duration expireAfterAccess = Duration.ofMinutes(5);
    }
}
```

## Caching Strategy by Component

### 1. Authentication Caching

**L1 Cache:**
- JWT token validation results (5 minutes)
- User session data (session duration)
- Permission checks (request scope)

**L2 Cache:**
- User authentication details (30 minutes)
- Role permissions (1 hour)
- OAuth tokens (token lifetime)

```java
@Service
public class AuthCacheService {
    
    @Cacheable(value = "auth-tokens", key = "#token", unless = "#result == null")
    public AuthResult validateToken(String token) {
        // Token validation logic
    }
    
    @Cacheable(value = "user-permissions", key = "#userId")
    public Set<Permission> getUserPermissions(Long userId) {
        // Permission retrieval logic
    }
}
```

### 2. User Profile Caching

**L1 Cache:**
- Current user profile (session duration)
- User preferences (session duration)

**L2 Cache:**
- User profile data (15 minutes)
- User roles and status (30 minutes)

```java
@Service
public class UserCacheService {
    
    @Cacheable(value = "user-profiles", key = "#userId")
    public UserProfile getUserProfile(Long userId) {
        // User profile retrieval
    }
    
    @CacheEvict(value = "user-profiles", key = "#userId")
    public void invalidateUserProfile(Long userId) {
        // Called when user data is updated
    }
}
```

### 3. Verification Data Caching

**L1 Cache:**
- Current verification status (request scope)
- Verification requirements (application lifetime)

**L2 Cache:**
- Verification status (5 minutes)
- Verification requirements (24 hours)
- Document metadata (1 hour)

```java
@Service
public class VerificationCacheService {
    
    @Cacheable(value = "verification-requirements", key = "#type")
    public VerificationRequirements getRequirements(String type) {
        // Static requirements data
    }
    
    @Cacheable(value = "verification-status", key = "#userId + ':' + #type")
    public VerificationStatus getStatus(Long userId, String type) {
        // User verification status
    }
}
```

### 4. Static Data Caching

**L1 Cache:**
- Error messages (application lifetime)
- Configuration values (application lifetime)

**L2 Cache:**
- Lookup data (24 hours)
- System configuration (1 hour)
- Reference data (12 hours)

## Error Handling

### Cache Failure Handling

```java
@Component
public class CacheErrorHandler implements CacheErrorHandler {
    
    @Override
    public void handleCacheGetError(RuntimeException exception, Cache cache, Object key) {
        log.warn("Cache get error for key: {} in cache: {}", key, cache.getName(), exception);
        // Continue without cache
    }
    
    @Override
    public void handleCachePutError(RuntimeException exception, Cache cache, Object key, Object value) {
        log.error("Cache put error for key: {} in cache: {}", key, cache.getName(), exception);
        // Continue without caching
    }
}
```

### Fallback Strategy

```java
@Service
public class CacheableUserService {
    
    public UserProfile getUserProfile(Long userId) {
        try {
            // Try L2 cache first
            UserProfile cached = l2Cache.get("user:" + userId, UserProfile.class);
            if (cached != null) return cached;
            
            // Fallback to database
            UserProfile profile = userRepository.findById(userId);
            
            // Cache for future requests
            l2Cache.put("user:" + userId, profile, Duration.ofMinutes(15));
            
            return profile;
        } catch (Exception e) {
            log.error("Cache error, falling back to database", e);
            return userRepository.findById(userId);
        }
    }
}
```

## Testing Strategy

### Cache Testing Approach

1. **Unit Tests**
   - Cache hit/miss scenarios
   - TTL expiration testing
   - Cache eviction testing

2. **Integration Tests**
   - Redis connectivity testing
   - Cache consistency testing
   - Failover testing

3. **Performance Tests**
   - Cache performance benchmarks
   - Memory usage testing
   - Concurrent access testing

### Test Configuration

```java
@TestConfiguration
public class CacheTestConfig {
    
    @Bean
    @Primary
    public CacheManager testCacheManager() {
        return new ConcurrentMapCacheManager();
    }
    
    @Bean
    public EmbeddedRedisServer embeddedRedisServer() {
        return new EmbeddedRedisServer(6370);
    }
}
```

## Monitoring and Metrics

### Cache Metrics Collection

```java
@Component
public class CacheMetrics {
    
    private final MeterRegistry meterRegistry;
    private final Counter cacheHits;
    private final Counter cacheMisses;
    private final Timer cacheOperationTime;
    
    public void recordCacheHit(String cacheName) {
        cacheHits.increment(Tags.of("cache", cacheName));
    }
    
    public void recordCacheMiss(String cacheName) {
        cacheMisses.increment(Tags.of("cache", cacheName));
    }
}
```

### Health Checks

```java
@Component
public class CacheHealthIndicator implements HealthIndicator {
    
    @Override
    public Health health() {
        try {
            redisTemplate.opsForValue().get("health-check");
            return Health.up()
                .withDetail("redis", "Available")
                .withDetail("l1-cache", "Active")
                .build();
        } catch (Exception e) {
            return Health.down()
                .withDetail("redis", "Unavailable")
                .withException(e)
                .build();
        }
    }
}
```

## Configuration Examples

### Application Properties

```properties
# Redis Configuration
app.cache.redis.host=localhost
app.cache.redis.port=6379
app.cache.redis.password=
app.cache.redis.database=0
app.cache.redis.default-ttl=PT30M

# L1 Cache Configuration
app.cache.l1.max-size=1000
app.cache.l1.expire-after-write=PT10M
app.cache.l1.expire-after-access=PT5M

# Cache-specific configurations
app.cache.configs.user-profiles.ttl=PT15M
app.cache.configs.auth-tokens.ttl=PT5M
app.cache.configs.verification-requirements.ttl=PT24H
app.cache.configs.verification-status.ttl=PT5M

# Hibernate L2 Cache
spring.jpa.properties.hibernate.cache.use_second_level_cache=true
spring.jpa.properties.hibernate.cache.region.factory_class=org.hibernate.cache.jcache.JCacheRegionFactory
```

### Docker Compose for Redis

```yaml
version: '3.8'
services:
  redis:
    image: redis:7-alpine
    ports:
      - "6379:6379"
    volumes:
      - redis_data:/data
    command: redis-server --appendonly yes
    
  redis-replica:
    image: redis:7-alpine
    ports:
      - "6380:6379"
    command: redis-server --replicaof redis 6379
    depends_on:
      - redis

volumes:
  redis_data:
```

## Security Considerations

### Cache Security Measures

1. **Data Encryption**
   - Encrypt sensitive data before caching
   - Use Redis AUTH for connection security
   - Implement TLS for Redis connections

2. **Access Control**
   - Restrict Redis access to application servers
   - Use network segmentation
   - Implement cache key namespacing

3. **Data Sanitization**
   - Remove sensitive data from cache keys
   - Implement automatic PII detection
   - Use shorter TTL for sensitive data

```java
@Component
public class SecureCacheService {
    
    public void cacheSensitiveData(String key, Object data, Duration ttl) {
        String encryptedData = encryptionService.encrypt(data);
        String hashedKey = DigestUtils.sha256Hex(key);
        cacheService.put(hashedKey, encryptedData, ttl);
    }
}
```

This design provides a comprehensive caching strategy that will significantly improve your Disaster Management System's performance while maintaining data consistency and security.