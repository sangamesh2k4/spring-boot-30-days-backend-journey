package com.example.demo.config;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final UserRepository userRepository;

    public DataLoader(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // Only add if DB is empty
        if (userRepository.count() == 0) {
            User user = new User();
            user.setName("Sangamesh");
            user.setUsername("sangamesh");
            user.setEmail("sangamesh@example.com");
            user.setPassword("password123");

            userRepository.save(user);
            System.out.println("✅ DUMMY USER ADDED: ID = " + user.getId());
        }
    }
}