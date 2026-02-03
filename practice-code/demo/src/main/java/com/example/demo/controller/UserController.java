package com.example.demo.controller;
/*
import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import com.example.demo.dto.UserResponseDto;
import com.example.demo.dto.UserRequestDto;
import com.example.demo.dto.PageResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.util.List;


@Tag(name = "User APIs", description = "Operations related to users")
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    // Constructor Injection
    public UserController(UserService userService) {
        this.userService = userService;
    }

    // CREATE USER
    @Operation(summary = "Create a new user")
    @PostMapping
    public ResponseEntity<UserResponseDto> createUser(
            @Valid @RequestBody UserRequestDto dto) {

        return ResponseEntity
                .status(201)
                .body(userService.createUser(dto));
    }






    // GET ALL USERS
    @Operation(summary = "Get all users")
    @GetMapping("getallusers")
    public ResponseEntity<List<UserResponseDto>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }


    // GET USER BY ID
    @Operation(summary = "Get user by user Id")
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    //update
    @Operation(summary = "update user")
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDto> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserRequestDto dto) {

        return ResponseEntity.ok(userService.updateUser(id, dto));
    }

    //delete
    @Operation(summary = "delete user")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    //paginated get api
    @Operation(summary = "paginating i.e customizing retrive limit of data")
    @GetMapping("/paged")
    public ResponseEntity<PageResponseDto<UserResponseDto>> getUsersPaged(Pageable pageable) {
        return ResponseEntity.ok(userService.getUserWithPaginatiion(pageable));
    }

    //filter
    @Operation(summary = "filtering data")
    @GetMapping
    public ResponseEntity<List<UserResponseDto>> getUsers(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String email) {

        return ResponseEntity.ok(userService.searchUsers(name, email));
    }

  /*  //search
    @Operation(summary = "searching user in database")
    @GetMapping("/search")
    public ResponseEntity<List<UserResponseDto>> advancedSearch(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String email) {

        return ResponseEntity.ok(
                userService.searchUsersAdvanced(name, email)
        );
    } }*/


//day-27


/*
import com.example.demo.dto.UserResponseDto; // Ensure you have this or use User entity
import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers; // ⚠️ Import this!

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // ✅ WRAPPED: We use Mono.fromCallable to bridge the gap
    @GetMapping
    public Mono<ResponseEntity<List<UserResponseDto>>> getAll() {
        return Mono.fromCallable(() -> {
                    // This runs the blocking Service + DB logic
                    return userService.getAllUsers();
                })
                .subscribeOn(Schedulers.boundedElastic()) // 🚀 Run on a worker thread, not the main path
                .map(ResponseEntity::ok);
    }

    // ✅ WRAPPED
    @GetMapping("/{id}")
    public Mono<ResponseEntity<UserResponseDto>> getUser(@PathVariable Long id) {
        return Mono.fromCallable(() -> {
                    // This runs the blocking Service + DB logic
                    return userService.getUserById(id);
                })
                .subscribeOn(Schedulers.boundedElastic())
                .map(ResponseEntity::ok);
    }

    // ✅ WRAPPED
    @PostMapping
    public Mono<ResponseEntity<UserResponseDto>> create(@RequestBody com.example.demo.dto.UserRequestDto user) {
        return Mono.fromCallable(() -> {
                    return userService.createUser(user);
                })
                .subscribeOn(Schedulers.boundedElastic())
                .map(ResponseEntity::ok);
    }
}*/

//day-28 testing

import com.example.demo.service.UserService;
import com.example.demo.entity.User;
import com.example.demo.exception.ResourceNotFoundException; // 👈 Add this line!
import com.example.demo.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users") // ✅ This matches your test URL!
public class UserController {

    @Autowired
    private UserRepository userRepository;
    private UserService userService;

    @GetMapping("/force-error")
    public void forceError() {
        throw new RuntimeException("Forced Crash for Testing");
    }

    @GetMapping("/test-error")
    public void throwError() {
        throw new RuntimeException("Forced exception");
    }

    @GetMapping
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @GetMapping("/{id}")
    public User getUser(@PathVariable Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        // This RuntimeException triggers the handler above!
    }

    // Add this for the Admin test
    @GetMapping("/admin")
    public String adminEndpoint() {
        return "Admin Area";
    }

    @PostMapping
    public ResponseEntity<User> createUser(@jakarta.validation.Valid @RequestBody User user) {
        // Use .body() here, NOT .content()
        return ResponseEntity.ok().body(userRepository.save(user));
    }
    // 👇 Add this method so your test has something to hit!
    /*@GetMapping("/api/users/force-error")
    public void forceError() {
        throw new RuntimeException("Forced Crash for Testing");
    }*/


}
