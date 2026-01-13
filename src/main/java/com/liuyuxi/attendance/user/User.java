package com.liuyuxi.attendance.user;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_seq")
    @SequenceGenerator(name = "user_seq", sequenceName = "user_seq", allocationSize = 1)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, length = 100)  // 新加：明文密码
    private String password;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected User() {}  // JPA 需要

    public User(String username, String password) {
        this.username = username;
        this.password = password;  // 明文存
        this.createdAt = LocalDateTime.now();
    }

    // getter
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
}