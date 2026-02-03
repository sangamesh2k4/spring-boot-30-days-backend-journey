package com.example.demo.repository;

import com.example.demo.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldSaveUser() {
        // Given
        User user = new User();
        user.setUsername("admin");
        user.setEmail("admin@gmail.com");
        user.setPassword("encoded-password");

        // ✅ FIX: Set the mandatory Name field
        user.setName("Admin User");

        // When
        User saved = userRepository.save(user);

        // Then
        assertNotNull(saved.getId());
        assertEquals("admin", saved.getUsername());
    }

    @Test
    void shouldFindUserByUsername() {
        // Given
        User user = new User();
        user.setUsername("testuser");
        user.setEmail("test@gmail.com");
        user.setPassword("pwd");

        // ✅ FIX: Set the mandatory Name field
        user.setName("Test User");

        userRepository.save(user);

        // When
        Optional<User> result = userRepository.findByUsername("testuser");

        // Then
        assertTrue(result.isPresent());
        assertEquals("test@gmail.com", result.get().getEmail());
    }

    @Test
    void shouldReturnAllUsers() {
        // Given
        User u1 = new User();
        u1.setUsername("A");
        u1.setEmail("a@gmail.com");
        u1.setPassword("p");
        u1.setName("User A"); // ✅ FIX

        User u2 = new User();
        u2.setUsername("B");
        u2.setEmail("b@gmail.com");
        u2.setPassword("p");
        u2.setName("User B"); // ✅ FIX

        userRepository.save(u1);
        userRepository.save(u2);

        // When
        List<User> users = userRepository.findAll();

        // Then
        assertTrue(users.size() >= 2);
    }

    // ... inside UserRepositoryTest class ...

    // 9️⃣ Test: Pagination (Page 1 of 2)
    @Test
    void shouldReturnPagedUsers() {
        // Given: Create 10 users
        for (int i = 1; i <= 10; i++) {
            User user = new User();
            user.setUsername("user" + i);
            user.setEmail("user" + i + "@gmail.com");
            user.setPassword("pwd");
            user.setName("User " + i); // ✅ FIX: Mandatory field!
            userRepository.save(user);
        }

        // When: Request Page 0 (First Page) with Size 5
        Pageable pageable = PageRequest.of(0, 5);
        Page<User> page = userRepository.findAll(pageable);

        // Then
        assertEquals(5, page.getContent().size()); // Should have 5 users
        assertEquals(10, page.getTotalElements()); // Total records in DB
        assertEquals(2, page.getTotalPages());     // 10 records / 5 per page = 2 pages
    }

    // 🔟 Test: Sorting (A-Z vs Z-A)
    @Test
    void shouldReturnUsersSortedByUsernameDesc() {
        // Given
        createAndSaveUser("A", "a@test.com", "User A");
        createAndSaveUser("C", "c@test.com", "User C");
        createAndSaveUser("B", "b@test.com", "User B");

        // When: Sort by Username DESC (Z -> A)
        List<User> users = userRepository.findAll(Sort.by(Sort.Direction.DESC, "username"));

        // Then: Order should be C, B, A
        assertEquals("C", users.get(0).getUsername());
        assertEquals("B", users.get(1).getUsername());
        assertEquals("A", users.get(2).getUsername());
    }

    // 1️⃣1️⃣ Test: Pagination + Sorting Combined
    @Test
    void shouldReturnSortedPagedUsers() {
        // Given: Create 6 users (user1 ... user6)
        for (int i = 1; i <= 6; i++) {
            createAndSaveUser("user" + i, "u" + i + "@test.com", "User " + i);
        }

        // When: Request Page 0, Size 3, Sorted by Username DESC (user6 first)
        Pageable pageable = PageRequest.of(0, 3, Sort.by("username").descending());
        Page<User> page = userRepository.findAll(pageable);

        // Then
        assertEquals(3, page.getContent().size());
        assertEquals("user6", page.getContent().get(0).getUsername()); // First item is largest
    }

    // 🛠️ Helper method to keep tests clean
    private void createAndSaveUser(String username, String email, String name) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword("pwd");
        user.setName(name); // ✅ Mandatory!
        userRepository.save(user);
    }
}