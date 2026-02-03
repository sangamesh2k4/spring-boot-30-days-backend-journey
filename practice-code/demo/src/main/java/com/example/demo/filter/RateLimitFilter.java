package com.example.demo.filter;
/*
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

    @Component
    public class RateLimitFilter extends OncePerRequestFilter {

        private static final int MAX_REQUESTS = 5;
        private static final long WINDOW_MS = 60_000; // 1 minute

        private final Map<String, List<Long>> requestMap = new ConcurrentHashMap<>();

        @Override
        protected void doFilterInternal(
                HttpServletRequest request,
                HttpServletResponse response,
                FilterChain filterChain)
                throws ServletException, IOException {

            String path = request.getRequestURI();

            // Apply only to auth endpoints
            if (path.startsWith("/auth/login") || path.startsWith("/auth/refresh")) {

                String ip = request.getRemoteAddr();
                long now = System.currentTimeMillis();

                requestMap.putIfAbsent(ip, new ArrayList<>());
                List<Long> timestamps = requestMap.get(ip);

                // Remove old requests
                timestamps.removeIf(time -> time + WINDOW_MS < now);

                if (timestamps.size() >= MAX_REQUESTS) {
                    response.setStatus(429);
                    response.getWriter().write("Too many requests. Try again later.");
                    return;
                }

                timestamps.add(now);
            }

            filterChain.doFilter(request, response);
        }
    }
*/
