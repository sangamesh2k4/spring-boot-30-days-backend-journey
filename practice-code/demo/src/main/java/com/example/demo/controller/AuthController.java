package com.example.demo.controller;
/*
import com.example.demo.dto.AuthResponse;
import com.example.demo.dto.LoginRequestDto;
import com.example.demo.dto.RegisterRequestDto;
import com.example.demo.entity.RefreshToken;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.repository.RefreshTokenRepository;
import com.example.demo.repository.RoleRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.JwtUtil;
import com.example.demo.service.RefreshTokenService;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final RefreshTokenService refreshTokenService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtUtil jwtUtil,
                          RefreshTokenService refreshTokenService,
                          RefreshTokenRepository refreshTokenRepository,
                          UserRepository userRepository,
                          RoleRepository roleRepository,
                          PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.refreshTokenService = refreshTokenService;
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // 1️⃣ REGISTER
    @PostMapping("/register")
    public String register(@RequestBody RegisterRequestDto dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new RuntimeException("ROLE_USER not found"));

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setName(dto.getName());
        user.setPassword(passwordEncoder.encode(dto.getPassword())); // 🔒 Hashed!
        user.setRoles(Set.of(userRole));

        userRepository.save(user);

        return "User registered successfully";
    }

    // 2️⃣ LOGIN
    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequestDto request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        UserDetails userDetails = (UserDetails) auth.getPrincipal();

        List<String> roles = userDetails.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .toList();

        String accessToken = jwtUtil.generateAccessToken(userDetails.getUsername(), roles);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(userDetails.getUsername());

        return new AuthResponse(accessToken, refreshToken.getToken());
    }

    // 3️⃣ REFRESH (With Rotation & DB Role Check)
    @PostMapping("/refresh")
    public AuthResponse refresh(@RequestBody Map<String, String> request) {
        String requestToken = request.get("refreshToken");

        RefreshToken oldToken = refreshTokenRepository.findByToken(requestToken)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        refreshTokenService.verifyAndRotate(oldToken);

        // Fetch REAL User Roles from DB
        User user = userRepository.findByUsername(oldToken.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .toList();

        String newAccessToken = jwtUtil.generateAccessToken(user.getUsername(), roles);
        RefreshToken newRefreshToken = refreshTokenService.createRefreshToken(user.getUsername());

        return new AuthResponse(newAccessToken, newRefreshToken.getToken());
    }

    // 4️⃣ LOGOUT
    @PostMapping("/logout")
    public String logout(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        refreshTokenService.logout(username);
        return "Logged out from all devices";
    }
}*/
//day-26

import com.example.demo.dto.AuthResponse;
import com.example.demo.entity.RefreshToken;
import com.example.demo.exception.ReuseDetectedException;
import com.example.demo.security.JwtUtil;
import com.example.demo.service.RedisRefreshTokenService;
import com.example.demo.service.RefreshTokenService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    // 1. Declare the service
    private final RefreshTokenService refreshTokenService;
    private final RedisRefreshTokenService redisRefreshTokenService;
    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    // Update your constructor to include it
    public AuthController(RefreshTokenService refreshTokenService,RedisRefreshTokenService redisRefreshTokenService,
                          JwtUtil jwtUtil,
                          UserDetailsService userDetailsService) {
        this.refreshTokenService = refreshTokenService;
        this.jwtUtil = jwtUtil;
        this.redisRefreshTokenService=redisRefreshTokenService;
        this.userDetailsService = userDetailsService;
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody Map<String, String> loginRequest) {
        String username = loginRequest.get("username");

        // In a real app, you'd verify the password here first!

        // 1. Create the initial Refresh Token
        RefreshToken rt = refreshTokenService.create(username);

        // 2. Fetch roles for the Access Token
        var userDetails = userDetailsService.loadUserByUsername(username);
        List<String> roles = userDetails.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        // 3. Generate the first Access Token
        String accessToken = jwtUtil.generateAccessToken(username, roles);

        return new AuthResponse(accessToken, rt.getToken());
    }


    @PostMapping("/refresh")
    public Mono<ResponseEntity<Object>> refresh(@RequestBody Map<String, String> request) {
        return Mono.fromCallable(() -> {
                    String tokenStr = request.get("refreshToken");

                    // 1. Verify (This might throw ReuseDetectedException)
                    String username = redisRefreshTokenService.verifyWithReuseDetection(tokenStr);

                    // 2. Rotate
                    String newRefreshToken = redisRefreshTokenService.rotate(tokenStr);

                    // 3. Generate Access Token
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                    List<String> roles = userDetails.getAuthorities().stream()
                            .map(GrantedAuthority::getAuthority)
                            .toList();

                    String accessToken = jwtUtil.generateAccessToken(username, roles);

                    return new AuthResponse(accessToken, newRefreshToken);
                })
                .subscribeOn(Schedulers.boundedElastic())
                .map(response -> ResponseEntity.ok((Object) response)) // Success Case

                // 🚨 HANDLE THE SPECIFIC SECURITY EXCEPTION
                .onErrorResume(ReuseDetectedException.class, ex -> {
                    // Trigger the Global Logout Logic here
                    redisRefreshTokenService.revokeAllForUser(ex.getUsername());

                    // Return a clean 403 Forbidden response instead of crashing with 500
                    return Mono.just(ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body(Map.of("error", "Security Alert: Token reuse detected. Session revoked.")));
                })

                // 🚨 HANDLE GENERIC ERRORS
                .onErrorResume(e -> {
                    System.err.println("❌ ERROR IN REFRESH: " + e.getMessage()); // Print stack trace to console
                    return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body(Map.of("error", e.getMessage())));
                });
    }

    @GetMapping
    public Flux<String> getAllUsers() {
        // Flux is the Reactive version of a List
        return Flux.just("Sangamesh", "John Doe", "Jane Smith");
    }

}