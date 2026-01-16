package com.liuyuxi.attendance.auth;

import com.liuyuxi.attendance.user.User;
import com.liuyuxi.attendance.user.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final UserRepository userRepository;

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody RegisterRequest request) {
        // 检查用户名是否存在
        if (userRepository.findByUsername(request.username()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "用户名已存在"
            ));
        }

        // 创建新用户，密码明文存
        User newUser = new User(request.username(), request.password());
        User saved = userRepository.save(newUser);

        return ResponseEntity.ok(Map.of(
                "message", "注册成功",
                "userId", saved.getId(),
                "username", saved.getUsername()
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest request) {
        // 找用户
        User user = userRepository.findByUsername(request.username())
                .orElse(null);

        // 不存在 或 密码不对（明文比对）
        if (user == null || !user.getPassword().equals(request.password())) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "用户名或密码错误"
            ));
        }

        // 成功，返回 userId
        return ResponseEntity.ok(Map.of(
                "message", "登录成功",
                "userId", user.getId(),
                "username", user.getUsername(),
                "workStartTime", user.getWorkStartTime() != null ? user.getWorkStartTime().toString().substring(0, 5) : "09:00",
                "workEndTime", user.getWorkEndTime() != null ? user.getWorkEndTime().toString().substring(0, 5) : "17:30",
                "monthlyWorkTimeLimit", user.getMonthlyWorkTimeLimit() != null ? user.getMonthlyWorkTimeLimit() : 160
        ));
    }

    @PutMapping("/settings")
    public ResponseEntity<Map<String, Object>> updateSettings(@RequestHeader("X-User-Id") Long userId, @RequestBody SettingsRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        if (request.workStartTime() != null) {
            user.setWorkStartTime(java.time.LocalTime.parse(request.workStartTime()));
        }
        if (request.workEndTime() != null) {
            user.setWorkEndTime(java.time.LocalTime.parse(request.workEndTime()));
        }
        if (request.monthlyWorkTimeLimit() != null) {
            user.setMonthlyWorkTimeLimit(request.monthlyWorkTimeLimit());
        }

        userRepository.save(user);

        return ResponseEntity.ok(Map.of("message", "设置已更新"));
    }

    // 简单记录类（接收登录请求）
    record LoginRequest(String username, String password) {}

    // 简单记录类（接收请求体）
    record RegisterRequest(String username, String password) {}

    record SettingsRequest(String workStartTime, String workEndTime, Integer monthlyWorkTimeLimit) {}
}