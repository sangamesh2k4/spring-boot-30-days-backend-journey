/*package com.example.demo.security;

import com.example.demo.filter.RateLimitFilter;
import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;


import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final RateLimitFilter rateLimitFilter;

    public JwtAuthenticationFilter(JwtUtil jwtUtil, RateLimitFilter rateLimitFilter) {
        this.rateLimitFilter=rateLimitFilter;
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {

            String token = header.substring(7);

            if (jwtUtil.validate(token)) {

                Claims claims = jwtUtil.extractClaims(token);

                String username = claims.getSubject();
                List<String> roles = claims.get("roles", List.class);
                List<SimpleGrantedAuthority> authorities = roles.stream()
                        .map(SimpleGrantedAuthority::new)
                        .toList();

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                username,
                                null,
                                authorities
                        );

                SecurityContextHolder.getContext().setAuthentication(authentication);

                System.out.println("AUTH SET WITH ROLES: " + authorities);
            }
        }

        filterChain.doFilter(request, response);
    }
}*/
package com.example.demo.security;

//import com.example.demo.service.TokenBlacklistService;
//import io.jsonwebtoken.Jwts;
//import io.jsonwebtoken.security.Keys;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.cloud.gateway.filter.GatewayFilter;
//import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.HttpStatus;
//import org.springframework.stereotype.Component;
//import org.springframework.web.server.ServerWebExchange;
//import reactor.core.publisher.Mono;
//
//import javax.crypto.SecretKey;
//import java.nio.charset.StandardCharsets;
//
//@Component
//public class JwtAuthenticationFilter extends AbstractGatewayFilterFactory<JwtAuthenticationFilter.Config> {
//
//    @Autowired
//    private TokenBlacklistService blacklistService; // Inject the blacklist service
//
//    @Value("${jwt.secret:MySecretKeyHereMySecretKeyHereMySecretKeyHere}")
//    private String secretKey;
//
//    public JwtAuthenticationFilter() {
//        super(Config.class);
//    }
//
//    @Override
//    public GatewayFilter apply(Config config) {
//        return (exchange, chain) -> {
//
//            // 1. Check if Header is present
//            if (!exchange.getRequest().getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
//                return onError(exchange, HttpStatus.UNAUTHORIZED);
//            }
//
//            // 2. Extract Token
//            String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
//            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
//                return onError(exchange, HttpStatus.UNAUTHORIZED);
//            }
//            String token = authHeader.substring(7);
//
//            // 3. Validate Signature
//            try {
//                SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
//                Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
//            } catch (Exception e) {
//                return onError(exchange, HttpStatus.UNAUTHORIZED);
//            }
//
//            // 4. CHECK BLACKLIST (Async)
//            return blacklistService.isBlacklisted(token)
//                    .flatMap(isBlacklisted -> {
//                        if (isBlacklisted) {
//                            // Token is in Redis -> Block Request
//                            return onError(exchange, HttpStatus.UNAUTHORIZED);
//                        }
//                        // Token is clean -> Forward Request
//                        return chain.filter(exchange);
//                    });
//        };
//    }
//
//    private Mono<Void> onError(ServerWebExchange exchange, HttpStatus status) {
//        exchange.getResponse().setStatusCode(status);
//        return exchange.getResponse().setComplete();
//    }
//
//    public static class Config { }
//}
//day28 testing


import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import io.jsonwebtoken.Claims;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // 1. Get the Authorization Header
        String authHeader = request.getHeader("Authorization");

        // 2. Check if it starts with "Bearer "
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7); // Remove "Bearer " prefix

            // 3. Validate the Token
            if (jwtUtil.validate(token)) {
                Claims claims = jwtUtil.extractClaims(token);
                String username = claims.getSubject();
                List<String> roles = claims.get("roles", List.class);

                // 4. Create the Authentication Object (User ID Card)
                // We convert "ROLE_ADMIN" strings into GrantedAuthority objects
                var authorities = roles.stream()
                        .map(SimpleGrantedAuthority::new)
                        .collect(Collectors.toList());

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(username, null, authorities);

                // 5. Tell Spring Security: "This user is valid!"
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        // 6. Continue the request chain
        filterChain.doFilter(request, response);
    }
}