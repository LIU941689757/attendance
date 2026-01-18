package com.liuyuxi.attendance;

import com.liuyuxi.attendance.config.SystemConfig;
import com.liuyuxi.attendance.config.SystemConfigRepository;
import com.liuyuxi.attendance.user.User;
import com.liuyuxi.attendance.user.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 数据初始化器
 * 在应用启动时自动运行，确保基础数据（如管理员账号、系统版本）已就绪
 */
@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(UserRepository userRepository, SystemConfigRepository configRepository) {
        return args -> {
            // 1. 初始化管理员账号 (如果不存在)
            // 默认账号: admin / 123456
            User admin = userRepository.findByUsername("admin")
                    .orElseGet(() -> {
                        User newUser = new User("admin", "123456");
                        return userRepository.save(newUser);
                    });
            
            // 2. 初始化系统版本号
            // 若数据库中无版本记录，则写入默认版本
            configRepository.findById("app_version")
                    .orElseGet(() -> configRepository.save(new SystemConfig("app_version", "1.0.26.0")));

            System.out.println("=== 系统初始化完成 ===");
            System.out.println("测试账号: admin (ID: " + admin.getId() + ")");
        };
    }
}