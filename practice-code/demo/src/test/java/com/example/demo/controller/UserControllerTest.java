package com.example.demo.controller;

/*import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional   // ✅ rollback after each test
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setup() {
        // No deleteAll() needed — rollback handles cleanup
    }

    // ❌ UNAUTHENTICATED USER SHOULD GET 401
    @Test
    void shouldReturn401_whenNoAuthentication() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isUnauthorized());
    }

    // ✅ AUTHENTICATED USER SHOULD GET 200
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void shouldReturnUsers_whenAuthenticated() throws Exception {
        // Arrange
        User user = new User();
        user.setUsername("user");
        user.setPassword("password");
        user.setEmail("user@test.com");
        user.setName("Test User");
        userRepository.save(user);

        // Act + Assert
        mockMvc.perform(get("/api/users")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    // ❌ USER TRYING ADMIN ENDPOINT → 403
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void shouldReturn403_whenUserAccessesAdminEndpoint() throws Exception {
        mockMvc.perform(get("/api/users/admin"))
                .andExpect(status().isForbidden());
    }

    // ✅ ADMIN ACCESS → 200
    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void shouldAllowAdminAccess() throws Exception {
        mockMvc.perform(get("/api/users/admin"))
                .andExpect(status().isOk());
    }
}*/
//jwt based user controller test

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.JwtUtil;
import com.example.demo.service.UserService;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserRepository userRepository;

    // ✅ REQUIRED: We need the REAL Service to test Caching logic
    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    private String userToken;
    private String adminToken;

    @BeforeEach
    void setup() {
        userToken = jwtUtil.generateAccessToken(
                "user",
                List.of("ROLE_USER")
        );

        adminToken = jwtUtil.generateAccessToken(
                "admin",
                List.of("ROLE_ADMIN")
        );
    }

    // 🔒 NO TOKEN
    @Test
    void shouldReturn401_whenNoAuthentication() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isUnauthorized());
    }

    // 👤 USER → USER API
    @Test
    @WithMockUser(username = "user", roles ={"USER"})
    void shouldReturn200_whenUserAccessesUserEndpoint() throws Exception {
        mockMvc.perform(get("/api/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken))
                .andExpect(status().isOk());
    }

    // 👤 USER → ADMIN API
    @Test
    @WithMockUser(username = "user", roles ={"USER"})
    void shouldReturn403_whenUserAccessesAdminEndpoint() throws Exception {
        mockMvc.perform(get("/api/users/admin")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken))
                .andExpect(status().isForbidden());
    }

    // 👑 ADMIN → ADMIN API
    @Test
    @WithMockUser(username = "admin", roles={"ADMIN"})
    void shouldReturn200_whenAdminAccessesAdminEndpoint() throws Exception {
        mockMvc.perform(get("/api/users/admin")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk());
    }

    @NotBlank
    private String name;

    @Test
    @WithMockUser(roles ="ADMIN")
    void shouldReturn400_whenInvalidRequestBody() throws Exception{
        String invalidJson="""
            {
            "name":"",
            "email":"invalid email"
        }
        """;
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson)) // .content() is ONLY for this 'perform' block
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void whenUserIsNotFound() throws Exception{
        mockMvc.perform(get("/api/users/99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldReturnStructureErrorResponse() throws Exception{
        mockMvc.perform(get("/api/users/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect((jsonPath("$.message").exists()))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldReturn500_whenUnexpectedExceptionOccurs() throws Exception {

        mockMvc.perform(get("/api/users/test-error"))
                .andExpect(status().isInternalServerError());
    }

    @Autowired
    private org.springframework.context.ApplicationContext applicationContext;


    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldRespondFastEnough() throws Exception {
        long startTime = System.currentTimeMillis(); // ⏱️ Start Timer

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk());

        long endTime = System.currentTimeMillis(); // ⏱️ Stop Timer
        long duration = endTime - startTime;

        System.out.println("⚡ Request took: " + duration + "ms");

        // Assert it is fast (e.g., under 1000ms)
        if (duration > 1000) {
            throw new AssertionError("Response too slow! Took " + duration + "ms");
        }
    }

}

