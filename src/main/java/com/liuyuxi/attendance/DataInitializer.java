package com.liuyuxi.attendance;

import com.liuyuxi.attendance.user.User;
import com.liuyuxi.attendance.user.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(UserRepository userRepository) {
        return args -> {
            // 确保有 admin 用户（明文密码 123456）
            User admin = userRepository.findByUsername("admin")
                    .orElseGet(() -> {
                        User newUser = new User("admin", "123456");
                        return userRepository.save(newUser);
                    });

            System.out.println("=== 测试用户 admin 已准备好 (id=" + admin.getId() + ") ===");
        };
    }
}