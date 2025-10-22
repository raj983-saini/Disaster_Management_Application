package com.example.userservice.service.cache;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CacheStats {
    private String cacheName;
    private long hitCount;
    private long missCount;
    private long size;
    private double hitRatio;
    
    public double getHitRatio() {
        long total = hitCount + missCount;
        return total == 0 ? 0.0 : (double) hitCount / total;
    }
}