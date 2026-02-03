package com.example.demo.service;

/*import com.example.demo.entity.RefreshToken;
import com.example.demo.repository.RefreshTokenRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;
/*old service before day 22
@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${jwt.refresh.expiration}")
    private long refreshExpiration;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    public RefreshToken createRefreshToken(String username) {

        // delete old tokens (rotation)
        refreshTokenRepository.deleteByUsername(username);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setUsername(username);
        refreshToken.setExpiryDate(
                Instant.now().plusMillis(refreshExpiration)
        );

        return refreshTokenRepository.save(refreshToken);
    }

    public RefreshToken verifyExpiration(RefreshToken token) {
        if (token.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(token);
            throw new RuntimeException("Refresh token expired");
        }
        return token;
    }

}
//new code of refresh token service with rotation feature on day-22
@Service
@Transactional
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${jwt.refresh.expiration}")
    private long refreshExpiration;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    // 🔁 CREATE (ON LOGIN)
    public RefreshToken createRefreshToken(String username) {

        // HARDENED LOGIN: remove old sessions
        refreshTokenRepository.deleteByUsername(username);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUsername(username);
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setExpiryDate(Instant.now().plusMillis(refreshExpiration));
        refreshToken.setRevoked(false);

        return refreshTokenRepository.save(refreshToken);
    }

    // 🔍 VERIFY (ON REFRESH)
    public RefreshToken verifyAndRotate(RefreshToken token) {

        if (token.isRevoked()) {
            throw new RuntimeException("Refresh token already used");
        }

        if (token.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(token);
            throw new RuntimeException("Refresh token expired");
        }

        // ROTATION STEP
        token.setRevoked(true);
        refreshTokenRepository.save(token);

        return token;
    }

    // 🚪 LOGOUT (ALL DEVICES)
    public void logout(String username) {
        refreshTokenRepository.deleteByUsername(username);
    }
}*/

import com.example.demo.entity.RefreshToken;
import com.example.demo.repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

//day-26
@Service
public class RefreshTokenService {

    @Value("${jwt.refresh.expiration}")
    private long refreshExpirationMs;

    private final RefreshTokenRepository repository;
    private final ReactiveRedisTemplate<String, Object> redisTemplate;

    public RefreshTokenService(RefreshTokenRepository repository, ReactiveRedisTemplate<String, Object> redisTemplate) {
        this.repository = repository;
        this.redisTemplate = redisTemplate;
    }

    // Create new refresh token
    public RefreshToken create(String username) {
        RefreshToken token = new RefreshToken();
        token.setUsername(username);
        token.setToken(UUID.randomUUID().toString());
        token.setExpiryDate(
                Instant.now().plusMillis(refreshExpirationMs)
        );
        return repository.save(token);
    }

    // Rotate refresh token
    // Change return type to Mono<RefreshToken> to make it Reactive
    // Change the return type from 'RefreshToken' to 'Mono<RefreshToken>'
    public Mono<RefreshToken> rotate(RefreshToken oldToken) {
        // 1. Logic for SQL (Blocking)
        oldToken.setRevoked(true);
        RefreshToken newToken = create(oldToken.getUsername()); // This saves New to SQL
        oldToken.setReplacedByToken(newToken.getToken());
        repository.save(oldToken); // This saves Old to SQL

        // 2. The Bridge to Redis (Reactive)
        // We MUST return the result of rotateTokens for Redis to actually save anything
        return rotateTokens(oldToken.getToken(), newToken.getToken(), oldToken.getUsername())
                .thenReturn(newToken);
    }

    // Validate refresh token
    public RefreshToken verify(String token) {

        RefreshToken rt = repository.findByToken(token)
                .orElseThrow(() ->
                        new RuntimeException("Invalid refresh token"));

        if (rt.isRevoked()) {
            throw new RuntimeException("Refresh token reuse detected");
        }

        if (rt.getExpiryDate().isBefore(Instant.now())) {
            throw new RuntimeException("Refresh token expired");
        }

        return rt;
    }
    public Mono<Void> rotateTokens(String oldToken, String newToken, String username) {
        String oldKey = "rt:" + oldToken;
        String newKey = "rt:" + newToken;

        // 1. Update Old Token: Set revoked=true and link to new token
        Map<String, String> oldData = Map.of(
                "revoked", "true",
                "replaced_by", newToken
        );

        // 2. Create New Token: Set revoked=false
        Map<String, String> newData = new HashMap<>();
        newData.put("revoked", "false");
        newData.put("replaced_by", "null");
        newData.put("username", username);

        return redisTemplate.opsForHash().putAll(oldKey, oldData)
                .doOnSuccess(s -> System.out.println("✅ SUCCESSFULLY SAVED OLD TOKEN TO REDIS: " + oldKey))
                .then(redisTemplate.opsForHash().putAll(newKey, newData))
                .doOnSuccess(s -> System.out.println("✅ SUCCESSFULLY SAVED NEW TOKEN TO REDIS: " + newKey))
                .then(redisTemplate.expire(oldKey, Duration.ofDays(7)))
                .then(redisTemplate.expire(newKey, Duration.ofDays(7)))
                .then();
    }
}


