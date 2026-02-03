package com.example.demo.entity;

import jakarta.persistence.*;
import java.io.Serializable; // ⚠️ 1. CRITICAL for Redis Caching!

@Entity
@Table(name = "users")
public class User implements Serializable { // ⚠️ 2. Must implement Serializable

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @jakarta.validation.constraints.NotBlank(message = "Name is required")
    private String name;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, unique = true)
    @jakarta.validation.constraints.Email(message = "Invalid email")
    private String email;

    // ⚠️ 3. I commented this out completely because it was causing the crash.
    // If you fix your Role entity later, you can uncomment ALL of this block.
    /*
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();
    */

    // --- Getters and Setters ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() { // You were missing the getter for Name
        return name;
    }

    // ⚠️ 4. Commented out Getters/Setters for Roles (Matches the field above)
    /*
    public Set<Role> getRoles() {
        return roles;
    }

    public void setRoles(Set<Role> roles) {
        this.roles = roles;
    }
    */
}