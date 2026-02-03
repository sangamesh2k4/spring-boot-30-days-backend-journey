package com.example.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Service
public class TokenBlacklistService {

    @Autowired
    private ReactiveStringRedisTemplate redisTemplate;

    // Adds token to Redis with a timeout (TTL)
    public Mono<Boolean> blacklistToken(String token, long expiryMillis) {
        return redisTemplate.opsForValue()
                .set("blacklist:" + token, "revoked", Duration.ofMillis(expiryMillis));
    }

    // Checks if token exists in Redis
    public Mono<Boolean> isBlacklisted(String token) {
        return redisTemplate.hasKey("blacklist:" + token);
    }
}