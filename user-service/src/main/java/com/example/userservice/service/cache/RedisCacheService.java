package com.example.userservice.service.cache;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class RedisCacheService implements CacheService {

    private final RedisTemplate<String, Object> redisTemplate;

    @Autowired
    public RedisCacheService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> type) {
        try {
            Object value = redisTemplate.opsForValue().get(key);
            if (value != null && type.isInstance(value)) {
                return (T) value;
            }
            return null;
        } catch (Exception e) {
            log.error("Error getting value from cache for key: {}", key, e);
            return null;
        }
    }

    @Override
    public void put(String key, Object value, Duration ttl) {
        try {
            redisTemplate.opsForValue().set(key, value, ttl.toMillis(), TimeUnit.MILLISECONDS);
            log.debug("Cached value for key: {} with TTL: {}", key, ttl);
        } catch (Exception e) {
            log.error("Error putting value in cache for key: {}", key, e);
        }
    }

    @Override
    public void put(String key, Object value) {
        try {
            redisTemplate.opsForValue().set(key, value);
            log.debug("Cached value for key: {}", key);
        } catch (Exception e) {
            log.error("Error putting value in cache for key: {}", key, e);
        }
    }

    @Override
    public void evict(String key) {
        try {
            redisTemplate.delete(key);
            log.debug("Evicted cache key: {}", key);
        } catch (Exception e) {
            log.error("Error evicting cache key: {}", key, e);
        }
    }

    @Override
    public void evictPattern(String pattern) {
        try {
            Set<String> keys = redisTemplate.keys(pattern);
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
                log.debug("Evicted {} keys matching pattern: {}", keys.size(), pattern);
            }
        } catch (Exception e) {
            log.error("Error evicting cache pattern: {}", pattern, e);
        }
    }

    @Override
    public boolean exists(String key) {
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        } catch (Exception e) {
            log.error("Error checking cache key existence: {}", key, e);
            return false;
        }
    }

    @Override
    public void clear(String cacheName) {
        try {
            evictPattern(cacheName + ":*");
            log.info("Cleared cache: {}", cacheName);
        } catch (Exception e) {
            log.error("Error clearing cache: {}", cacheName, e);
        }
    }

    @Override
    public CacheStats getStats(String cacheName) {
        // Basic implementation - in production you might want to use Redis INFO commands
        try {
            Set<String> keys = redisTemplate.keys(cacheName + ":*");
            long size = keys != null ? keys.size() : 0;
            return new CacheStats(cacheName, 0, 0, size, 0.0);
        } catch (Exception e) {
            log.error("Error getting cache stats for: {}", cacheName, e);
            return new CacheStats(cacheName, 0, 0, 0, 0.0);
        }
    }
}