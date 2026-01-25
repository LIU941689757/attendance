package com.liuyuxi.attendance.auth;

import com.liuyuxi.attendance.user.User;
import com.liuyuxi.attendance.user.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证控制器
 *
 * 这个类负责处理用户的注册、登录以及个人账户相关的操作。
 * 它是系统安全的第一道防线，确保只有合法的用户才能进入系统。
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class AuthController {

    private final UserRepository userRepository;

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * 用户注册
     *
     * 接收新用户的注册信息，校验通过后在数据库中创建新账号。
     *
     * @param request 包含用户名、密码及其他个人信息的注册请求体
     * @return 注册结果（成功或失败信息）
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody RegisterRequest request) {
        // 1. 基础校验：密码长度不能过短
        if (request.password() == null || request.password().length() < 8) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "密码长度不能少于8位"
            ));
        }

        // 2. 唯一性校验：检查用户名是否已被占用
        if (userRepository.findByUsername(request.username()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "用户名已存在"
            ));
        }

        // 3. 创建用户实体对象
        // 注意：在实际生产环境中，密码必须加密存储（如使用 BCrypt），此处仅为演示或简易实现
        User newUser = new User(request.username(), request.password());
        
        // 4. 填充用户的详细信息
        if (request.fullName() != null) newUser.setFullName(request.fullName());
        
        // 设置工号：如果有提供则使用，否则自动生成一个临时的
        if (request.employeeId() != null && !request.employeeId().isEmpty()) {
            newUser.setEmployeeId(request.employeeId());
        } else {
            // 简单的自动生成逻辑，防止工号为空
            newUser.setEmployeeId("EMP" + System.currentTimeMillis() % 10000);
        }

        if (request.phone() != null) newUser.setPhone(request.phone());
        if (request.email() != null) newUser.setEmail(request.email());
        
        // 设置考勤规则（上下班时间、午休时间等）
        if (request.workStartTime() != null) {
            newUser.setWorkStartTime(java.time.LocalTime.parse(request.workStartTime()));
        }
        if (request.workEndTime() != null) {
            newUser.setWorkEndTime(java.time.LocalTime.parse(request.workEndTime()));
        }
        if (request.monthlyWorkTimeLimit() != null) {
            newUser.setMonthlyWorkTimeLimit(request.monthlyWorkTimeLimit());
        }
        if (request.restStartTime() != null) {
            newUser.setRestStartTime(java.time.LocalTime.parse(request.restStartTime()));
        }
        if (request.restEndTime() != null) {
            newUser.setRestEndTime(java.time.LocalTime.parse(request.restEndTime()));
        }

        // 5. 保存到数据库
        User saved = userRepository.save(newUser);

        // 6. 返回成功响应
        return ResponseEntity.ok(Map.of(
                "message", "注册成功",
                "userId", saved.getId(),
                "username", saved.getUsername()
            ));
    }

    /**
     * 用户登录
     *
     * 验证用户的身份凭证（用户名和密码），验证通过后返回用户信息。
     *
     * @param request 包含用户名和密码的登录请求体
     * @return 登录结果，包含用户ID、角色、权限以及考勤配置等信息
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest request) {
        // 1. 根据用户名查找用户
        User user = userRepository.findByUsername(request.username())
                .orElse(null);

        // 2. 验证密码
        // 如果用户不存在或密码不匹配，返回错误
        if (user == null || !user.getPassword().equals(request.password())) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "用户名或密码错误"
            ));
        }

        // 3. 登录成功，准备返回数据
        // 获取用户拥有的页面访问权限
        java.util.Set<String> permissions = user.getAccessiblePages().stream()
                .map(com.liuyuxi.attendance.user.SysPage::getCode)
                .collect(java.util.stream.Collectors.toSet());

        // 构造返回的 JSON 对象
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("message", "登录成功");
        response.put("userId", user.getId());
        response.put("username", user.getUsername());
        response.put("employeeId", user.getEmployeeId());
        response.put("role", user.getRole());
        response.put("permissions", permissions);
        
        // 返回考勤配置，供前端展示或逻辑判断
        response.put("workStartTime", user.getWorkStartTime() != null ? user.getWorkStartTime().toString().substring(0, 5) : "09:00");
        response.put("workEndTime", user.getWorkEndTime() != null ? user.getWorkEndTime().toString().substring(0, 5) : "17:30");
        response.put("monthlyWorkTimeLimit", user.getMonthlyWorkTimeLimit() != null ? user.getMonthlyWorkTimeLimit() : 160);
        
        // 返回个人资料信息
        response.put("fullName", user.getFullName());
        response.put("avatarUrl", user.getAvatarUrl());
        response.put("department", user.getDepartment());
        response.put("position", user.getPosition());
        response.put("email", user.getEmail());
        response.put("phone", user.getPhone());
        response.put("bio", user.getBio());

        return ResponseEntity.ok(response);
    }

    /**
     * 获取个人资料
     *
     * 用于前端在页面刷新或重新加载时，根据 User-ID 获取最新的用户信息。
     *
     * @param userId 从请求头中获取的用户ID
     * @return 用户的详细信息
     */
    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getProfile(@RequestHeader("X-User-Id") Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 获取权限列表
        java.util.Set<String> permissions = user.getAccessiblePages().stream()
                .map(com.liuyuxi.attendance.user.SysPage::getCode)
                .collect(java.util.stream.Collectors.toSet());

        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("userId", user.getId());
        response.put("username", user.getUsername());
        response.put("employeeId", user.getEmployeeId());
        response.put("role", user.getRole());
        response.put("permissions", permissions);
        
        // 考勤设置信息
        response.put("workStartTime", user.getWorkStartTime() != null ? user.getWorkStartTime().toString().substring(0, 5) : "09:00");
        response.put("workEndTime", user.getWorkEndTime() != null ? user.getWorkEndTime().toString().substring(0, 5) : "17:30");
        response.put("monthlyWorkTimeLimit", user.getMonthlyWorkTimeLimit() != null ? user.getMonthlyWorkTimeLimit() : 160);
        response.put("restStartTime", user.getRestStartTime() != null ? user.getRestStartTime().toString().substring(0, 5) : "12:00");
        response.put("restEndTime", user.getRestEndTime() != null ? user.getRestEndTime().toString().substring(0, 5) : "13:30");

        // 个人资料字段
        response.put("fullName", user.getFullName());
        response.put("avatarUrl", user.getAvatarUrl());
        response.put("department", user.getDepartment());
        response.put("position", user.getPosition());
        response.put("email", user.getEmail());
        response.put("phone", user.getPhone());
        response.put("bio", user.getBio());

        return ResponseEntity.ok(response);
    }

    /**
     * 更新考勤设置
     *
     * 用户可以自行调整部分考勤规则，如上下班时间和午休时间。
     *
     * @param userId  用户ID
     * @param request 包含新设置的请求体
     * @return 操作结果
     */
    @PutMapping("/settings")
    public ResponseEntity<Map<String, Object>> updateSettings(@RequestHeader("X-User-Id") Long userId, @RequestBody SettingsRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 仅更新请求中提供的非空字段
        if (request.workStartTime() != null) {
            user.setWorkStartTime(java.time.LocalTime.parse(request.workStartTime()));
        }
        if (request.workEndTime() != null) {
            user.setWorkEndTime(java.time.LocalTime.parse(request.workEndTime()));
        }
        if (request.monthlyWorkTimeLimit() != null) {
            user.setMonthlyWorkTimeLimit(request.monthlyWorkTimeLimit());
        }
        if (request.restStartTime() != null) {
            user.setRestStartTime(java.time.LocalTime.parse(request.restStartTime()));
        }
        if (request.restEndTime() != null) {
            user.setRestEndTime(java.time.LocalTime.parse(request.restEndTime()));
        }

        userRepository.save(user);

        return ResponseEntity.ok(Map.of("message", "设置已更新"));
    }

    /**
     * 更新个人资料
     *
     * 用户修改自己的基本信息，如姓名、头像、联系方式等。
     *
     * @param userId  用户ID
     * @param request 包含新资料的请求体
     * @return 操作结果
     */
    @PutMapping("/profile")
    public ResponseEntity<Map<String, Object>> updateProfile(@RequestHeader("X-User-Id") Long userId, @RequestBody ProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        if (request.fullName() != null) user.setFullName(request.fullName());
        if (request.avatarUrl() != null) user.setAvatarUrl(request.avatarUrl());
        if (request.department() != null) user.setDepartment(request.department());
        if (request.position() != null) user.setPosition(request.position());
        if (request.email() != null) user.setEmail(request.email());
        if (request.phone() != null) user.setPhone(request.phone());
        if (request.bio() != null) user.setBio(request.bio());

        userRepository.save(user);

        return ResponseEntity.ok(Map.of("message", "个人资料已更新"));
    }

    // --- 数据传输对象 (DTO) 定义 ---

    // 登录请求参数
    record LoginRequest(String username, String password) {}

    // 注册请求参数
    record RegisterRequest(
        String username, 
        String password,
        String fullName,
        String employeeId,
        String phone,
        String email,
        String workStartTime,
        String workEndTime,
        Integer monthlyWorkTimeLimit,
        String restStartTime,
        String restEndTime
    ) {}

    // 设置更新请求参数
    record SettingsRequest(String workStartTime, String workEndTime, Integer monthlyWorkTimeLimit, String restStartTime, String restEndTime) {}
    
    // 个人资料更新请求参数
    record ProfileRequest(String fullName, String avatarUrl, String department, String position, String email, String phone, String bio) {}

    // 修改密码请求参数
    record ChangePasswordRequest(String oldPassword, String newPassword) {}

    /**
     * 修改密码
     *
     * 用户主动修改自己的登录密码。
     *
     * @param userId  用户ID
     * @param request 包含旧密码和新密码的请求体
     * @return 修改结果
     */
    @PostMapping("/change-password")
    public ResponseEntity<Map<String, Object>> changePassword(@RequestHeader("X-User-Id") Long userId, @RequestBody ChangePasswordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 验证旧密码是否正确
        if (!user.getPassword().equals(request.oldPassword())) {
            return ResponseEntity.badRequest().body(Map.of("message", "旧密码错误"));
        }

        // 验证新密码强度
        if (request.newPassword() == null || request.newPassword().length() < 8) {
            return ResponseEntity.badRequest().body(Map.of("message", "新密码长度不能少于8位"));
        }

        // 更新密码
        user.setPassword(request.newPassword());
        userRepository.save(user);

        return ResponseEntity.ok(Map.of("message", "密码修改成功"));
    }
}
