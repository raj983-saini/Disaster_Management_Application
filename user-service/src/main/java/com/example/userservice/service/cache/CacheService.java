package com.example.userservice.service.cache;

import java.time.Duration;

public interface CacheService {
    
    /**
     * Get value from cache by key
     */
    <T> T get(String key, Class<T> type);
    
    /**
     * Put value in cache with TTL
     */
    void put(String key, Object value, Duration ttl);
    
    /**
     * Put value in cache with default TTL
     */
    void put(String key, Object value);
    
    /**
     * Remove specific key from cache
     */
    void evict(String key);
    
    /**
     * Remove all keys matching pattern
     */
    void evictPattern(String pattern);
    
    /**
     * Check if key exists in cache
     */
    boolean exists(String key);
    
    /**
     * Clear entire cache
     */
    void clear(String cacheName);
    
    /**
     * Get cache statistics
     */
    CacheStats getStats(String cacheName);
}