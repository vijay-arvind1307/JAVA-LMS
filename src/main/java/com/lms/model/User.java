package com.lms.model;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "role", discriminatorType = DiscriminatorType.STRING)
public abstract class User {

    @Id
    @Column(name = "user_id")
    private Long userId;   // ✅ use Long (not int)

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String password;

    @Column(name = "role", insertable = false, updatable = false)
    private String role;

    public User() {
    }

    public User(Long userId, String name, String password) {
        this.userId = userId;
        this.name = name;
        this.password = password;
    }

    public User(String name, String password) {
        this.name = name;
        this.password = password;
    }

    // ✅ Getter
    public Long getUserId() {
        return userId;
    }

    public String getUserName() {
        return name;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    // ❌ REMOVE setUserId (IMPORTANT)

    public void setName(String name) {
        this.name = name;
    }

    public void setPassword(String pass) {
        this.password = pass;
    }

    public void displayRole() {
        System.out.println("Role: " + role);
    }
}