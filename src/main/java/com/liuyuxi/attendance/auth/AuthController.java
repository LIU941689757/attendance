package com.liuyuxi.attendance.auth;

import com.liuyuxi.attendance.user.User;
import com.liuyuxi.attendance.user.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 20250515  认证控制器
 * 20250515  处理注册、登录和用户设置
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final UserRepository userRepository;

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * 20250515  用户注册
     * 20250515  接收用户名密码，成功返回用户ID
     * 
     * @param request 20250515  注册请求体
     * @return        20250515  注册结果
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody RegisterRequest request) {
        // 20250515  0. 校验密码长度
        if (request.password() == null || request.password().length() < 8) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "密码长度不能少于8位"
            ));
        }

        // 20250515  1. 检查用户名是否已存在
        if (userRepository.findByUsername(request.username()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "用户名已存在"
            ));
        }

        // 20250515  2. 创建新用户（密码明文存储，生产环境建议加密）
        User newUser = new User(request.username(), request.password());
        User saved = userRepository.save(newUser);

        // 20250515  3. 返回成功信息
        return ResponseEntity.ok(Map.of(
                "message", "注册成功",
                "userId", saved.getId(),
                "username", saved.getUsername()
            ));
    }

    /**
     * 20250515  用户登录
     * 20250515  验证用户名密码，成功返回用户信息和考勤设置
     * 
     * @param request 20250515  登录请求体
     * @return        20250515  登录结果
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest request) {
        // 20250515  1. 查找用户
        User user = userRepository.findByUsername(request.username())
                .orElse(null);

        // 20250515  2. 验证密码
        if (user == null || !user.getPassword().equals(request.password())) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "用户名或密码错误"
            ));
        }

        // 20250515  3. 登录成功，返回用户基本信息及考勤配置
        java.util.Set<String> permissions = user.getAccessiblePages().stream()
                .map(com.liuyuxi.attendance.user.SysPage::getCode)
                .collect(java.util.stream.Collectors.toSet());

        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("message", "登录成功");
        response.put("userId", user.getId());
        response.put("username", user.getUsername());
        response.put("role", user.getRole());
        response.put("permissions", permissions);
        response.put("workStartTime", user.getWorkStartTime() != null ? user.getWorkStartTime().toString().substring(0, 5) : "09:00");
        response.put("workEndTime", user.getWorkEndTime() != null ? user.getWorkEndTime().toString().substring(0, 5) : "17:30");
        response.put("monthlyWorkTimeLimit", user.getMonthlyWorkTimeLimit() != null ? user.getMonthlyWorkTimeLimit() : 160);
        
        // 20250615  返回个人资料字段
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
     * 20250515  更新考勤设置
     * 20250515  修改上下班时间、月工时限制
     * 
     * @param userId  20250515  用户ID
     * @param request 20250515  设置更新请求体
     * @return        20250515  更新结果
     */
    @PutMapping("/settings")
    public ResponseEntity<Map<String, Object>> updateSettings(@RequestHeader("X-User-Id") Long userId, @RequestBody SettingsRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 20250515  更新非空字段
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
     * 20250615  更新个人资料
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

    // removed forgot/reset password endpoints

    // 20250515  请求体定义：登录
    record LoginRequest(String username, String password) {}

    // 20250515  请求体定义：注册
    record RegisterRequest(String username, String password) {}

    // 20250515  请求体定义：设置更新
    record SettingsRequest(String workStartTime, String workEndTime, Integer monthlyWorkTimeLimit, String restStartTime, String restEndTime) {}
    
    // 20250615  请求体定义：个人资料更新
    record ProfileRequest(String fullName, String avatarUrl, String department, String position, String email, String phone, String bio) {}

    // 20250515  请求体定义：修改密码
    record ChangePasswordRequest(String oldPassword, String newPassword) {}

    /**
     * 20250515  修改密码
     * 
     * @param userId  20250515  用户ID
     * @param request 20250515  修改密码请求体
     * @return        20250515  修改结果
     */
    @PostMapping("/change-password")
    public ResponseEntity<Map<String, Object>> changePassword(@RequestHeader("X-User-Id") Long userId, @RequestBody ChangePasswordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        if (!user.getPassword().equals(request.oldPassword())) {
            return ResponseEntity.badRequest().body(Map.of("message", "旧密码错误"));
        }

        if (request.newPassword() == null || request.newPassword().length() < 8) {
            return ResponseEntity.badRequest().body(Map.of("message", "新密码长度不能少于8位"));
        }

        user.setPassword(request.newPassword());
        userRepository.save(user);

        return ResponseEntity.ok(Map.of("message", "密码修改成功"));
    }
}
