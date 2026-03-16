package com.ecommerce.reconciliation.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class IdempotencyService {

    private static final Duration DEFAULT_TTL = Duration.ofDays(7);

    private final StringRedisTemplate redisTemplate;

    public IdempotencyService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean acquireEventLock(String providerEventId) {
        String key = "recon:idempotency:" + providerEventId;
        Boolean created = redisTemplate.opsForValue().setIfAbsent(key, "1", DEFAULT_TTL);
        return Boolean.TRUE.equals(created);
    }
}
