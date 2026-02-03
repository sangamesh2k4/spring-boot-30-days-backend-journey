package com.example.demo.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.security.core.userdetails.UserDetails;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.List;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    @Value("${jwt.access.expiration}")
    private long accessTokenExpiration;

    @Value("${jwt.secret}")
    private String jwtSecret;


    private Key key() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }


    public String generateToken(UserDetails userDetails) {

        List<String> roles = userDetails.getAuthorities()
                .stream()
                .map(a -> a.getAuthority())
                .toList();

        return Jwts.builder()
                .setSubject(userDetails.getUsername())
                .claim("roles", roles)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(key(), SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims extractClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public boolean validate(String token) {
        try {
            extractClaims(token);
            return true;
        } catch (JwtException e) {
            return false;
        }
    }

    public String generateAccessToken(String username, List<String> roles) {

        return Jwts.builder()
                .setSubject(username)                     // who the token belongs to
                .claim("roles", roles)                    // user roles
                .setIssuedAt(new Date())                  // token creation time
                .setExpiration(new Date(
                        System.currentTimeMillis() + accessTokenExpiration
                ))                                        // token expiry time
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();                               // build JWT
    }

}
