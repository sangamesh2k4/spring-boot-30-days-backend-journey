package com.example.demo.service;
/*
import com.example.demo.dto.UserRequestDto;
import com.example.demo.dto.UserResponseDto;
import com.example.demo.entity.User;
import com.example.demo.exception.UserNotFoundException;
import com.example.demo.repository.UserRepository;
import com.example.demo.dto.PageResponseDto;
import com.example.demo.specification.UserSpecification;
import com.example.demo.exception.ErrorResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

@Service
public class UserService {


    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository ,PasswordEncoder passwordEncoder ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    //maptodto method
    private UserResponseDto mapToDto(User user) {
        return new UserResponseDto(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getUsername() // Add this line!
        );
    }


    // Constructor Injection


    // CREATE

    public UserResponseDto createUser(UserRequestDto dto) {
        User user = new User();
        user.setUsername(dto.getName());
        user.setEmail(dto.getEmail());

        User savedUser = userRepository.save(user);

        return new UserResponseDto(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getEmail()
        );
    }

    // READ ALL
    public List<UserResponseDto> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(user -> new UserResponseDto(
                        user.getId(),
                        user.getUsername(),
                        user.getEmail()
                ))
                .toList();
    }

    //update user
    public UserResponseDto updateUser(Long id, UserRequestDto dto) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id " + id));

        user.setUsername(dto.getName());
        user.setEmail(dto.getEmail());

        User updatedUser = userRepository.save(user);

        return new UserResponseDto(
                updatedUser.getId(),
                updatedUser.getUsername(),
                updatedUser.getEmail()
        );
    }

    // READ BY ID
    public UserResponseDto getUserById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id " + id));

        return mapToDto(user);
    }
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException("User not found with id " + id);
        }
        userRepository.deleteById(id);
    }

    //paginatation
    public PageResponseDto<UserResponseDto> getUserWithPaginatiion(Pageable pageable){
        Page<UserResponseDto> page=userRepository.findAll(pageable).map(user-> new UserResponseDto(user.getId(), user.getUsername(), user.getEmail() ));
        return new PageResponseDto<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }
    //search and filter
    public List<UserResponseDto> searchUsers(String name, String email) {

        List<User> users;

        if (name != null && email != null) {
            users = userRepository.findByNameAndEmail(name, email);
        } else if (name != null) {
            users = userRepository.findByName(name);
        } else if (email != null) {
            users = userRepository.findByEmail(email);
        } else {
            users = userRepository.findAll();
        }

        return users.stream()
                .map(user -> new UserResponseDto(
                        user.getId(),
                        user.getUsername(),
                        user.getEmail()
                ))
                .toList();
    }

    //search
   /* public List<UserResponseDto> searchUsersAdvanced(String name, String email) {

        Specification<User> spec = Specification.where(null);

        if (name != null) {
            spec = spec.and(UserSpecification.hasName(name));
        }

        if (email != null) {
            spec = spec.and(UserSpecification.hasEmail(email));
        }

        return userRepository.findAll(spec)
                .stream()
                .map(user -> new UserResponseDto(
                        user.getId(),
                        user.getusername(),
                        user.getEmail()
                ))
                .toList();
    }}
*/
//day-27


import com.example.demo.dto.UserResponseDto;
import com.example.demo.dto.UserRequestDto;
import com.example.demo.entity.User;
import com.example.demo.exception.UserNotFoundException;
import com.example.demo.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory; // 👈 Standard logging interface
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    // 1. Initialize the Logger
    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // ✅ READ ALL
    @Cacheable(value = "users", key = "'all'")
    public List<UserResponseDto> getAllUsers() {
        // INFO = Important business event (DB access is expensive, so we log it)
        log.info("⚠️ CACHE MISS: Fetching ALL users from Database");

        simulateSlowDatabase();

        return userRepository.findAll()
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    // ✅ READ ONE
    @Cacheable(value = "user_profile", key = "#id")
    public UserResponseDto getUserById(Long id) {
        // INFO = Shows up in standard logs
        log.info("⚠️ CACHE MISS: Fetching User ID {} from Database", id);

        simulateSlowDatabase();

        User user = userRepository.findById(id)
                .orElseThrow(() -> {
                    // ERROR = Something actually went wrong
                    log.error("❌ User ID {} not found in Database", id);
                    return new UserNotFoundException("User not found");
                });

        return mapToDto(user);
    }

    // ♻️ CREATE
    @CacheEvict(value = "users", allEntries = true)
    public UserResponseDto createUser(UserRequestDto request) {
        log.info("🆕 Creating new user: {}", request.getUsername());

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setName(request.getName()); // Assuming you have this
        user.setPassword(request.getPassword()); // In real app, encode this!

        User savedUser = userRepository.save(user);

        return mapToDto(savedUser);
    }

    // ♻️ UPDATE
    @CacheEvict(value = {"users", "user_profile"}, allEntries = true)
    public UserResponseDto updateUser(Long id, UserRequestDto request) {
        log.info("🔄 Updating User ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());

        User updatedUser = userRepository.save(user);
        return mapToDto(updatedUser);
    }

    // ♻️ DELETE
    @CacheEvict(value = {"users", "user_profile"}, allEntries = true)
    public void deleteUser(Long id) {
        log.warn("🗑️ Deleting User ID: {}", id); // WARN = Critical action

        if (!userRepository.existsById(id)) {
            log.error("❌ Failed to delete. User ID {} does not exist", id);
            throw new RuntimeException("User not found");
        }
        userRepository.deleteById(id);
    }

    // --- Helpers ---

    private UserResponseDto mapToDto(User user) {
        // DEBUG = Detailed info (usually hidden in production)
        log.debug("Mapping User entity {} to DTO", user.getId());

        UserResponseDto dto = new UserResponseDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        return dto;
    }

    private void simulateSlowDatabase() {
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Thread interrupted during simulation", e);
        }
    }
}
