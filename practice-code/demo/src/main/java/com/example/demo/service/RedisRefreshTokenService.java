package com.example.demo.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import com.example.demo.exception.ReuseDetectedException;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class RedisRefreshTokenService {

    private static final String REFRESH_PREFIX = "refresh:";
    private static final String USER_REFRESH_PREFIX = "user_refresh:";

    private final StringRedisTemplate redisTemplate;

    @Value("${jwt.refresh.expiration}")
    private long refreshExpiryMs;

    public RedisRefreshTokenService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    // Create refresh token
    public String create(String username) {
        String token = UUID.randomUUID().toString();

        redisTemplate.opsForValue()
                .set(REFRESH_PREFIX + token, username,
                        refreshExpiryMs, TimeUnit.MILLISECONDS);

        redisTemplate.opsForSet()
                .add(USER_REFRESH_PREFIX + username, token);

        return token;
    }

    // Verify refresh token
    public String verifyWithReuseDetection(String token) {
        // 1. Fetch the value
        String value = redisTemplate.opsForValue().get(REFRESH_PREFIX + token);

        // Case 1: Token is completely gone (Expired or Invalid)
        if (value == null) {
            throw new RuntimeException("Refresh token expired or invalid");
        }

        // Case 2: Token exists but is a "Tombstone" (REUSE DETECTED!)
        // This implies the token was recently rotated, but someone is trying it again.
        if ("REVOKED_TOKEN".equals(value)) {
            System.out.println("🚨 SECURITY ALERT: Reuse detected for token: " + token);
            throw new RuntimeException("REFRESH_TOKEN_REUSE_DETECTED");
        }

        // Case 3: Valid Token (Value is the username)
        return value;
    }
    // Rotate refresh token
    public String rotate(String oldToken) {
        String username = verifyWithReuseDetection(oldToken);

        // ❌ OLD WAY: redisTemplate.delete(REFRESH_PREFIX + oldToken);

        // ✅ NEW WAY: Set Tombstone for 2 minutes
        redisTemplate.opsForValue().set(REFRESH_PREFIX + oldToken, "REVOKED_TOKEN", 2, TimeUnit.MINUTES);

        return create(username);
    }

    // 🚨 GLOBAL LOGOUT
    public void revokeAllForUser(String username) {

        Set<String> tokens =
                redisTemplate.opsForSet()
                        .members(USER_REFRESH_PREFIX + username);

        if (tokens != null) {
            for (String token : tokens) {
                redisTemplate.delete(REFRESH_PREFIX + token);
            }
        }

        redisTemplate.delete(USER_REFRESH_PREFIX + username);
    }
}

