package com.liuyuxi.attendance;

import com.liuyuxi.attendance.record.AttendanceRecord;
import com.liuyuxi.attendance.record.AttendanceRecordRepository;
import com.liuyuxi.attendance.record.PunchType;
import com.liuyuxi.attendance.user.User;
import com.liuyuxi.attendance.user.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(UserRepository userRepository,
                                      AttendanceRecordRepository recordRepository) {
        return args -> {
            // 确保有 admin 用户（明文密码 123456）
            User admin = userRepository.findByUsername("admin")
                    .orElseGet(() -> {
                        User newUser = new User("admin", "123456");
                        return userRepository.save(newUser);
                    });

            System.out.println("=== 测试用户 admin 已准备好 (id=" + admin.getId() + ") ===");

            // 插入一条测试上班打卡记录（只执行一次，防止重复）
            if (recordRepository.count() == 0) {
                AttendanceRecord inRecord = new AttendanceRecord(admin, PunchType.IN);
                recordRepository.save(inRecord);
                System.out.println("=== 已插入测试上班打卡记录 (IN) ===");
            }
        };
    }
}