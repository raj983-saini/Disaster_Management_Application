package com.example.userservice.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.interceptor.CacheErrorHandler;

@Slf4j
public class CustomCacheErrorHandler implements CacheErrorHandler {

    @Override
    public void handleCacheGetError(RuntimeException exception, Cache cache, Object key) {
        log.warn("Cache GET error for key '{}' in cache '{}': {}", key, cache.getName(), exception.getMessage());
        // Continue execution without cache - graceful degradation
    }

    @Override
    public void handleCachePutError(RuntimeException exception, Cache cache, Object key, Object value) {
        log.error("Cache PUT error for key '{}' in cache '{}': {}", key, cache.getName(), exception.getMessage());
        // Continue execution without caching
    }

    @Override
    public void handleCacheEvictError(RuntimeException exception, Cache cache, Object key) {
        log.error("Cache EVICT error for key '{}' in cache '{}': {}", key, cache.getName(), exception.getMessage());
        // Continue execution - eviction failure is not critical
    }

    @Override
    public void handleCacheClearError(RuntimeException exception, Cache cache) {
        log.error("Cache CLEAR error in cache '{}': {}", cache.getName(), exception.getMessage());
        // Continue execution - clear failure is not critical
    }
}