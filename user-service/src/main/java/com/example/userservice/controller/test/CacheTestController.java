package com.example.userservice.controller.test;

import com.example.shared_lib.dtos.ApiResponseDto;
import com.example.userservice.service.cache.CacheService;
import com.example.userservice.service.cache.CacheStats;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/test/cache")
@Slf4j
public class CacheTestController {

    private final CacheService cacheService;
    private final RedisTemplate<String, Object> redisTemplate;
    private final CacheManager cacheManager;

    @Autowired
    public CacheTestController(CacheService cacheService, 
                              RedisTemplate<String, Object> redisTemplate,
                              CacheManager cacheManager) {
        this.cacheService = cacheService;
        this.redisTemplate = redisTemplate;
        this.cacheManager = cacheManager;
    }

    @GetMapping("/health")
    public ResponseEntity<ApiResponseDto> testRedisConnection() {
        try {
            // Test Redis connectivity
            String result = redisTemplate.getConnectionFactory().getConnection().ping();
            
            Map<String, Object> response = new HashMap<>();
            response.put("redis_ping", result);
            response.put("status", "CONNECTED");
            response.put("cache_manager", cacheManager.getClass().getSimpleName());
            
            return ResponseEntity.ok(ApiResponseDto.success(response));
        } catch (Exception e) {
            log.error("Redis connection test failed", e);
            Map<String, Object> response = new HashMap<>();
            response.put("status", "FAILED");
            response.put("error", e.getMessage());
            return ResponseEntity.ok(ApiResponseDto.failed("Redis connection failed", response));
        }
    }

    @PostMapping("/put")
    public ResponseEntity<ApiResponseDto> putTestData(@RequestParam String key, 
                                                     @RequestParam String value,
                                                     @RequestParam(defaultValue = "300") long ttlSeconds) {
        try {
            cacheService.put(key, value, Duration.ofSeconds(ttlSeconds));
            
            Map<String, Object> response = new HashMap<>();
            response.put("action", "PUT");
            response.put("key", key);
            response.put("value", value);
            response.put("ttl_seconds", ttlSeconds);
            response.put("status", "SUCCESS");
            
            return ResponseEntity.ok(ApiResponseDto.success(response));
        } catch (Exception e) {
            log.error("Cache put operation failed", e);
            return ResponseEntity.ok(ApiResponseDto.failed("Cache put failed", e.getMessage()));
        }
    }

    @GetMapping("/get")
    public ResponseEntity<ApiResponseDto> getTestData(@RequestParam String key) {
        try {
            String value = cacheService.get(key, String.class);
            
            Map<String, Object> response = new HashMap<>();
            response.put("action", "GET");
            response.put("key", key);
            response.put("value", value);
            response.put("found", value != null);
            
            return ResponseEntity.ok(ApiResponseDto.success(response));
        } catch (Exception e) {
            log.error("Cache get operation failed", e);
            return ResponseEntity.ok(ApiResponseDto.failed("Cache get failed", e.getMessage()));
        }
    }

    @DeleteMapping("/evict")
    public ResponseEntity<ApiResponseDto> evictTestData(@RequestParam String key) {
        try {
            cacheService.evict(key);
            
            Map<String, Object> response = new HashMap<>();
            response.put("action", "EVICT");
            response.put("key", key);
            response.put("status", "SUCCESS");
            
            return ResponseEntity.ok(ApiResponseDto.success(response));
        } catch (Exception e) {
            log.error("Cache evict operation failed", e);
            return ResponseEntity.ok(ApiResponseDto.failed("Cache evict failed", e.getMessage()));
        }
    }

    @GetMapping("/keys")
    public ResponseEntity<ApiResponseDto> getAllKeys(@RequestParam(defaultValue = "*") String pattern) {
        try {
            Set<String> keys = redisTemplate.keys(pattern);
            
            Map<String, Object> response = new HashMap<>();
            response.put("pattern", pattern);
            response.put("keys", keys);
            response.put("count", keys != null ? keys.size() : 0);
            
            return ResponseEntity.ok(ApiResponseDto.success(response));
        } catch (Exception e) {
            log.error("Get keys operation failed", e);
            return ResponseEntity.ok(ApiResponseDto.failed("Get keys failed", e.getMessage()));
        }
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponseDto> getCacheStats(@RequestParam String cacheName) {
        try {
            CacheStats stats = cacheService.getStats(cacheName);
            return ResponseEntity.ok(ApiResponseDto.success(stats));
        } catch (Exception e) {
            log.error("Get cache stats failed", e);
            return ResponseEntity.ok(ApiResponseDto.failed("Get stats failed", e.getMessage()));
        }
    }

    @PostMapping("/clear")
    public ResponseEntity<ApiResponseDto> clearCache(@RequestParam String cacheName) {
        try {
            cacheService.clear(cacheName);
            
            Map<String, Object> response = new HashMap<>();
            response.put("action", "CLEAR");
            response.put("cache_name", cacheName);
            response.put("status", "SUCCESS");
            
            return ResponseEntity.ok(ApiResponseDto.success(response));
        } catch (Exception e) {
            log.error("Clear cache operation failed", e);
            return ResponseEntity.ok(ApiResponseDto.failed("Clear cache failed", e.getMessage()));
        }
    }
}