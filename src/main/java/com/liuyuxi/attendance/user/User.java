package com.liuyuxi.attendance.user;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 用户实体类 (User Entity)
 * <p>
 * 该类映射数据库中的 "users" 表，用于存储系统的所有用户信息。
 * 包含了用户的登录凭证、个人资料、以及考勤相关的配置（如规定的上下班时间）。
 * </p>
 */
@Entity
@Table(name = "users")
public class User {

    /**
     * 用户ID (Primary Key)
     * <p>
     * @Id: 标识该字段为主键。
     * @GeneratedValue: 指定主键生成策略为 SEQUENCE (序列)，适用于 Oracle/PostgreSQL 等数据库。
     * @SequenceGenerator: 定义具体的序列生成器 "user_seq"。
     * </p>
     */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_seq")
    @SequenceGenerator(name = "user_seq", sequenceName = "user_seq", allocationSize = 1)
    private Long id;

    /**
     * 用户名 (Username)
     * <p>
     * 用于系统登录的唯一标识。
     * nullable = false: 数据库字段不允许为空。
     * unique = true: 数据库字段必须唯一。
     * </p>
     */
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    /**
     * 工号 (Employee ID)
     * <p>
     * 员工在公司内部的唯一编号。
     * </p>
     */
    @Column(name = "employee_id", length = 20)
    private String employeeId;

    /**
     * 登录密码 (Password)
     * <p>
     * 存储用户的登录密码。
     * @JsonIgnore: 在序列化为 JSON 返回给前端时，忽略该字段，防止密码泄露。
     * </p>
     */
    @Column(nullable = false, length = 100)
    @JsonIgnore
    private String password;

    /**
     * 用户角色 (Role)
     * <p>
     * 标识用户的权限级别，如 "USER" (普通用户) 或 "ADMIN" (管理员)。
     * 默认为 "USER"。
     * </p>
     */
    @Column(nullable = false, length = 20)
    private String role = "USER";

    /**
     * 账户创建时间 (Creation Time)
     * <p>
     * 记录账号注册或创建的时间点。
     * </p>
     */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /**
     * 规定上班时间 (Scheduled Start Time)
     * <p>
     * 该用户每天应该开始工作的时间，例如 09:00。
     * 用于判断是否迟到。
     * </p>
     */
    @Column(name = "work_start_time")
    private LocalTime workStartTime;

    /**
     * 规定下班时间 (Scheduled End Time)
     * <p>
     * 该用户每天应该结束工作的时间，例如 18:00。
     * 用于判断是否早退。
     * </p>
     */
    @Column(name = "work_end_time")
    private LocalTime workEndTime;

    /**
     * 月度工时上限 (Monthly Work Time Limit)
     * <p>
     * 该用户每月工作的最大时长限制（小时），用于合规性检查。
     * </p>
     */
    @Column(name = "monthly_work_time_limit")
    private Integer monthlyWorkTimeLimit;

    /**
     * 休息开始时间 (Rest Start Time)
     * <p>
     * 每日午休或休息的开始时间。
     * </p>
     */
    @Column(name = "rest_start_time")
    private LocalTime restStartTime;

    /**
     * 休息结束时间 (Rest End Time)
     * <p>
     * 每日午休或休息的结束时间。
     * </p>
     */
    @Column(name = "rest_end_time")
    private LocalTime restEndTime;

    // --- 个人资料字段 (Profile Fields) ---

    /**
     * 全名 (Full Name)
     * <p>
     * 用户的真实姓名。
     * </p>
     */
    @Column(name = "full_name", length = 50)
    private String fullName;

    /**
     * 头像链接 (Avatar URL)
     * <p>
     * 用户头像图片的存储路径或 URL。
     * </p>
     */
    @Column(name = "avatar_url", length = 255)
    private String avatarUrl;

    /**
     * 部门 (Department)
     * <p>
     * 用户所属的部门名称。
     * </p>
     */
    @Column(length = 50)
    private String department;

    /**
     * 职位 (Position)
     * <p>
     * 用户的职位名称。
     * </p>
     */
    @Column(length = 50)
    private String position;

    /**
     * 电子邮箱 (Email)
     */
    @Column(length = 100)
    private String email;

    /**
     * 电话号码 (Phone)
     */
    @Column(length = 20)
    private String phone;

    /**
     * 个人简介 (Bio)
     */
    @Column(length = 500)
    private String bio;

    /**
     * 可访问的页面权限 (Accessible Pages)
     * <p>
     * 定义用户有权访问的系统页面。
     * @ManyToMany: 多对多关系，一个用户可以访问多个页面，一个页面也可以被多个用户访问。
     * @JoinTable: 定义关联表 "user_page_permissions"，用于存储用户和页面之间的映射关系。
     * fetch = FetchType.EAGER: 加载用户时立即加载权限列表。
     * </p>
     */
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "user_page_permissions",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "page_id")
    )
    private java.util.Set<SysPage> accessiblePages = new java.util.HashSet<>();

    /**
     * 无参构造函数
     * <p>
     * JPA 规范要求 Entity 必须有一个无参构造函数。
     * </p>
     */
    protected User() {}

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

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    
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
