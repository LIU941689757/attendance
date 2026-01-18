package com.liuyuxi.attendance.user;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 用户实体
 * 存储用户基础信息及考勤偏好设置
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

    @Column(nullable = false, length = 100)  // 演示目的：明文密码
    private String password;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /**
     * 规定上班时间 (如 09:00)
     */
    @Column(name = "work_start_time")
    private LocalTime workStartTime;

    /**
     * 规定下班时间 (如 17:30)
     */
    @Column(name = "work_end_time")
    private LocalTime workEndTime;

    /**
     * 月度工时目标 (小时)
     */
    @Column(name = "monthly_work_time_limit")
    private Integer monthlyWorkTimeLimit;

    protected User() {}  // JPA 需要

    public User(String username, String password) {
        this.username = username;
        this.password = password;
        this.createdAt = LocalDateTime.now();
    }

    // --- Getters and Setters ---
    
    public Long getId() { return id; }
    
    public String getUsername() { return username; }
    
    public String getPassword() { return password; }
    
    public LocalTime getWorkStartTime() { return workStartTime; }
    public void setWorkStartTime(LocalTime workStartTime) { this.workStartTime = workStartTime; }
    
    public LocalTime getWorkEndTime() { return workEndTime; }
    public void setWorkEndTime(LocalTime workEndTime) { this.workEndTime = workEndTime; }

    public Integer getMonthlyWorkTimeLimit() { return monthlyWorkTimeLimit; }
    public void setMonthlyWorkTimeLimit(Integer monthlyWorkTimeLimit) { this.monthlyWorkTimeLimit = monthlyWorkTimeLimit; }
}