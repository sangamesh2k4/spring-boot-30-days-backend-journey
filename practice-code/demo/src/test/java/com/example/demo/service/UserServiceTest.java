package com.example.demo.service;
/*
import com.example.demo.dto.UserRequestDto;
import com.example.demo.dto.UserResponseDto;
import com.example.demo.entity.User;
import com.example.demo.exception.UserNotFoundException;
import com.example.demo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.*;

public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setup(){
        MockitoAnnotations.openMocks(this);
    }

@Test
void shouldCreateUserSuccessfully(){

    UserRequestDto requestDto = new UserRequestDto();
    requestDto.setId(1L);
    requestDto.setName("Sangamesh");
    requestDto.setEmail("sangu@gmail.com");
    // requestDto.setRoles(List.of("ROLE_USER"))

    User user =new User();
    user.setId(1L);
    user.setName("Sangamesh");
    user.setEmail("sangu@gmail.com");

    when(userRepository.save(any(User.class))).thenReturn(user);

    User savedUser=userService.createUser(requestDto);

    assertNotNull(savedUser);
    assertEquals("Sangamesh",savedUser.getName());
    verify(userRepository, times(1)).save(any(User.class));

}

@Test
    void shouldReturnAllUsers(){
    User u1 = new User();
    u1.setId(1L);
    u1.setUsername("A");
    u1.setEmail("a@gmail.com");

    User u2 = new User();
    u2.setId(2L);
    u2.setUsername("B");
    u2.setEmail("b@gmail.com");

    List<User> users = List.of(u1, u2);


        when(userRepository.findAll()).thenReturn(users);
        List<User> result=userService.getAllUsers();
        assertEquals(2, result.size());

}
    @Test
    void shouldReturnUserById() {
        User user = new User(1L, "Test", "test@gmail.com");

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        User result = userService.getUserById(1L);

        assertEquals("Test", result.getName());
    }
    @Test
    void shouldThrowExceptionWhenUserNotFound() {
        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                UserNotFoundException.class,
                () -> userService.getUserById(1L)
        );
    }


}
*/

import com.example.demo.dto.UserRequestDto;
import com.example.demo.dto.UserResponseDto;
import com.example.demo.entity.User;
import com.example.demo.exception.UserNotFoundException;
import com.example.demo.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder; // Optional: If your service uses this

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder; // Added just in case your Service uses it

    @InjectMocks
    private UserService userService;

    // ✅ Test 1: Create User (DTO Input -> DTO Output)
    @Test
    void shouldCreateUserSuccessfully() {
        // 1. Given (The Input DTO)
        UserRequestDto requestDto = new UserRequestDto();
        requestDto.setUsername("Sangamesh");
        requestDto.setEmail("sangu@gmail.com");
        requestDto.setPassword("password123");

        // 2. Mocking (The Database/Repo uses Entities)
        User savedEntity = new User();
        savedEntity.setId(1L);
        savedEntity.setUsername("Sangamesh");
        savedEntity.setEmail("sangu@gmail.com");

        // Mock Password Encoder (to avoid NullPointerException if your service uses it)
        lenient().when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");

        // Mock Repository
        when(userRepository.save(any(User.class))).thenReturn(savedEntity);

        // 3. When
        UserResponseDto response = userService.createUser(requestDto);

        // 4. Then
        assertNotNull(response);
        assertEquals("Sangamesh", response.getUsername());
        verify(userRepository, times(1)).save(any(User.class));
    }

    // ✅ Test 2: Get All Users (Entity List -> DTO List)
    @Test
    void shouldReturnAllUsers() {
        // 1. Given (Repo returns Entities)
        User u1 = new User(); u1.setId(1L); u1.setUsername("A");
        User u2 = new User(); u2.setId(2L); u2.setUsername("B");
        List<User> userEntities = List.of(u1, u2);

        when(userRepository.findAll()).thenReturn(userEntities);

        // 2. When
        List<UserResponseDto> result = userService.getAllUsers();

        // 3. Then
        assertEquals(2, result.size());
        assertEquals("A", result.get(0).getUsername()); // Verify mapping
        verify(userRepository, times(1)).findAll();
    }

    // ✅ Test 3: Get User By ID (Entity -> DTO)
    @Test
    void shouldReturnUserById() {
        // 1. Given
        User user = new User();
        user.setId(1L);
        user.setUsername("Test");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        // 2. When
        UserResponseDto result = userService.getUserById(1L);

        // 3. Then
        assertEquals("Test", result.getUsername());
        verify(userRepository, times(1)).findById(1L);
    }

    // ✅ Test 4: Negative Scenario
    @Test
    void shouldThrowExceptionWhenUserNotFound() {
        // 1. Given
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        // 2. When & Then
        assertThrows(UserNotFoundException.class, () -> {
            userService.getUserById(99L);
        });

        verify(userRepository, times(1)).findById(99L);
    }
}