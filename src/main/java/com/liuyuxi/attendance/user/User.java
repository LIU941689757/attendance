package com.liuyuxi.attendance.user;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 20250501  用户实体
 * 20250501  存储用户基础信息及考勤偏好设置
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_seq")
    @SequenceGenerator(name = "user_seq", sequenceName = "user_seq", allocationSize = 1)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, length = 100)  // 20250501  演示目的：明文密码
    @JsonIgnore
    private String password;

    /**
     * 20250501  用户角色 (USER/ADMIN)
     */
    @Column(nullable = false, length = 20)
    private String role = "USER";

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /**
     * 20250501  规定上班时间 (如 09:00)
     */
    @Column(name = "work_start_time")
    private LocalTime workStartTime;

    /**
     * 20250501  规定下班时间 (如 17:30)
     */
    @Column(name = "work_end_time")
    private LocalTime workEndTime;

    /**
     * 20250501  月度工时目标 (小时)
     */
    @Column(name = "monthly_work_time_limit")
    private Integer monthlyWorkTimeLimit;

    @Column(name = "rest_start_time")
    private LocalTime restStartTime;

    @Column(name = "rest_end_time")
    private LocalTime restEndTime;

    // 20250615  个人资料字段
    @Column(name = "full_name", length = 50)
    private String fullName;

    @Column(name = "avatar_url", length = 255)
    private String avatarUrl;

    @Column(length = 50)
    private String department;

    @Column(length = 50)
    private String position;

    @Column(length = 100)
    private String email;

    @Column(length = 20)
    private String phone;

    @Column(length = 500)
    private String bio;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "user_page_permissions",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "page_id")
    )
    private java.util.Set<SysPage> accessiblePages = new java.util.HashSet<>();

    protected User() {}  // 20250501  JPA 需要

    public User(String username, String password) {
        this.username = username;
        this.password = password;
        this.createdAt = LocalDateTime.now();
    }

    // --- Getter 和 Setter 方法 ---
    
    public java.util.Set<SysPage> getAccessiblePages() { return accessiblePages; }
    public void setAccessiblePages(java.util.Set<SysPage> accessiblePages) { this.accessiblePages = accessiblePages; }

    public Long getId() { return id; }
    
    public String getUsername() { return username; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    
    public LocalTime getWorkStartTime() { return workStartTime; }
    public void setWorkStartTime(LocalTime workStartTime) { this.workStartTime = workStartTime; }
    
    public LocalTime getWorkEndTime() { return workEndTime; }
    public void setWorkEndTime(LocalTime workEndTime) { this.workEndTime = workEndTime; }

    public Integer getMonthlyWorkTimeLimit() { return monthlyWorkTimeLimit; }
    public void setMonthlyWorkTimeLimit(Integer monthlyWorkTimeLimit) { this.monthlyWorkTimeLimit = monthlyWorkTimeLimit; }

    public LocalTime getRestStartTime() { return restStartTime; }
    public void setRestStartTime(LocalTime restStartTime) { this.restStartTime = restStartTime; }

    public LocalTime getRestEndTime() { return restEndTime; }
    public void setRestEndTime(LocalTime restEndTime) { this.restEndTime = restEndTime; }

    // 20250615  个人资料 Getters/Setters
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
}
