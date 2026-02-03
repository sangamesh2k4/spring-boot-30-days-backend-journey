package com.example.demo.config; // Put in a 'config' package
//
//import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
//import org.springframework.stereotype.Component;
//import org.springframework.web.server.ServerWebExchange;
//import reactor.core.publisher.Mono;
//import org.springframework.http.HttpHeaders;
//
//@Component("userKeyResolver") // The name must match the YAML file
//public class UserKeyResolver implements KeyResolver {
//
//    @Override
//    public Mono<String> resolve(ServerWebExchange exchange) {
//        // 1. Try to get the Authorization header (JWT)
//        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
//
//        // 2. If present, use it as the key. If missing, treat as "anonymous"
//        return Mono.justOrEmpty(authHeader)
//                .defaultIfEmpty("anonymous");
//    }
//}