package com.liuyuxi.attendance;

import com.liuyuxi.attendance.config.SystemConfig;
import com.liuyuxi.attendance.config.SystemConfigRepository;
import com.liuyuxi.attendance.user.User;
import com.liuyuxi.attendance.user.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(UserRepository userRepository, SystemConfigRepository configRepository) {
        return args -> {
            // 确保有 admin 用户（明文密码 123456）
            User admin = userRepository.findByUsername("admin")
                    .orElseGet(() -> {
                        User newUser = new User("admin", "123456");
                        return userRepository.save(newUser);
                    });
            
            // 初始化版本号
            configRepository.findById("app_version")
                    .orElseGet(() -> configRepository.save(new SystemConfig("app_version", "1.0.26.0")));

            System.out.println("=== 测试用户 admin 已准备好 (id=" + admin.getId() + ") ===");
        };
    }
}