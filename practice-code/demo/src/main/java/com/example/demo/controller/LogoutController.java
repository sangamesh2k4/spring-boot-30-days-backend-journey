package com.example.demo.controller;

import com.example.demo.service.TokenBlacklistService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@RestController
@RequestMapping("/auth")
public class LogoutController {

    @Autowired
    private TokenBlacklistService blacklistService;

    @Value("${jwt.secret:MySecretKeyHereMySecretKeyHereMySecretKeyHere}")
    private String secretKey;

    @PostMapping("/logout")
    public Mono<ResponseEntity<String>> logout(@RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return Mono.just(ResponseEntity.badRequest().body("Invalid Header"));
        }

        String token = authHeader.substring(7);

        // Calculate how much time is left before the token expires
        long expiryMillis = getRemainingValidity(token);

        // Add to Blacklist
        return blacklistService.blacklistToken(token, expiryMillis)
                .map(success -> ResponseEntity.ok("Logged out successfully. Token blocked."));
    }

    private long getRemainingValidity(String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
            Date expiration = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody()
                    .getExpiration();

            long diff = expiration.getTime() - System.currentTimeMillis();
            return Math.max(diff, 0); // If negative, return 0
        } catch (Exception e) {
            return 0; // Invalid tokens behave as if expired
        }
    }
}