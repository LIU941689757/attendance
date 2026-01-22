package com.liuyuxi.attendance;

import com.liuyuxi.attendance.calendar.JapanHoliday;
import com.liuyuxi.attendance.calendar.JapanHolidayRepository;
import com.liuyuxi.attendance.config.SystemConfig;
import com.liuyuxi.attendance.config.SystemConfigRepository;
import com.liuyuxi.attendance.record.DailyAttendance;
import com.liuyuxi.attendance.record.DailyAttendanceRepository;
import com.liuyuxi.attendance.user.SysPage;
import com.liuyuxi.attendance.user.SysPageRepository;
import com.liuyuxi.attendance.user.User;
import com.liuyuxi.attendance.user.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.*;
import java.util.Arrays;
import java.util.HashSet;

/**
 * 20260118  数据初始化器
 * 20260118  在应用启动时自动运行，确保基础数据（如管理员账号、系统版本）已就绪
 */
@Configuration
public class DataInitializer {

    /**
     * 20260118  初始化应用数据
     * 
     * @param userRepository            20260118  用户数据仓库
     * @param configRepository          20260118  系统配置仓库
     * @param dailyAttendanceRepository 20260118  每日考勤仓库
     * @param holidayRepository         20260118  节假日仓库
     * @param pageRepository            20260118  页面权限仓库
     * @return                          20260118  CommandLineRunner 启动执行逻辑
     */
    @Bean
    public CommandLineRunner initData(UserRepository userRepository, 
                                    SystemConfigRepository configRepository,
                                    DailyAttendanceRepository dailyAttendanceRepository,
                                    JapanHolidayRepository holidayRepository,
                                    SysPageRepository pageRepository) {
        return args -> {
            // 20250522  0. 初始化页面权限定义
            initPages(pageRepository);

            // 20260118  1. 初始化管理员账号 (如果不存在)
            // 20260118  默认账号: admin / 123456
            User admin = userRepository.findByUsername("admin")
                    .orElseGet(() -> {
                        User newUser = new User("admin", "123456");
                        newUser.setRole("ADMIN");
                        return userRepository.save(newUser);
                    });
            
            // Ensure admin has all permissions
            if (admin.getAccessiblePages().isEmpty()) {
                admin.getAccessiblePages().add(pageRepository.findByCode("admin").orElseThrow());
                // admin.setAccessiblePages(new HashSet<>(pageRepository.findAll()));
                userRepository.save(admin);
            }
            
            // 20260118  2. 初始化系统版本号
            // 20260118  若数据库中无版本记录，则写入默认版本
            // 20260118  每次启动都更新为代码中定义的最新版本，确保数据库与代码同步
            SystemConfig versionConfig = configRepository.findById("app_version")
                    .orElse(new SystemConfig("app_version", "1.0.26.2"));
            versionConfig.setConfigValue("1.0.26.2"); // 强制更新为最新
            configRepository.save(versionConfig);

            // 20260118  3. 初始化节假日数据 (如果 2026 年没有数据)
            initHolidays(holidayRepository);

            // 20260118  4. 生成模拟用户和考勤数据 (如果只有admin用户)
            // Fix: Ensure all existing users (except admin) have default permissions
            userRepository.findAll().forEach(u -> {
                if (!"ADMIN".equals(u.getRole()) && u.getAccessiblePages().isEmpty()) {
                    u.getAccessiblePages().add(pageRepository.findByCode("home").orElseThrow());
                    u.getAccessiblePages().add(pageRepository.findByCode("records").orElseThrow());
                    u.getAccessiblePages().add(pageRepository.findByCode("settings").orElseThrow());
                    u.getAccessiblePages().add(pageRepository.findByCode("year_view").orElseThrow());
                    userRepository.save(u);
                }
            });

            // REMOVED: Mock data generation logic
            // if (userRepository.count() <= 1) {
            //     System.out.println("=== 正在生成 10 个模拟用户及考勤记录 ===");
            //     generateMockData(userRepository, dailyAttendanceRepository, pageRepository);
            // }

            System.out.println("=== 系统初始化完成 ===");
            System.out.println("测试账号: admin (ID: " + admin.getId() + ")");
        };
    }

    private void initPages(SysPageRepository pageRepository) {
        if (pageRepository.count() == 0) {
            pageRepository.saveAll(Arrays.asList(
                new SysPage("home", "Home", "Home Dashboard"),
                new SysPage("records", "Records", "Attendance Records"),
                new SysPage("settings", "Settings", "User Settings"),
                new SysPage("year_view", "Year View", "Yearly Calendar View"),
                new SysPage("admin", "Admin", "Admin Panel")
            ));
        }
    }

    /**
     * 20260118  初始化 2026 年节假日
     * @param holidayRepository 20260118 节假日仓库
     */
    private void initHolidays(JapanHolidayRepository holidayRepository) {
        LocalDate checkDate = LocalDate.of(2026, 1, 1);
        if (!holidayRepository.existsById(checkDate)) {
            System.out.println("=== 正在初始化 2026 年节假日数据 ===");
            holidayRepository.saveAll(Arrays.asList(
                new JapanHoliday(LocalDate.of(2026, 1, 1), "元日"),
                new JapanHoliday(LocalDate.of(2026, 1, 12), "成人の日"),
                new JapanHoliday(LocalDate.of(2026, 2, 11), "建国記念の日"),
                new JapanHoliday(LocalDate.of(2026, 2, 23), "天皇誕生日"),
                new JapanHoliday(LocalDate.of(2026, 3, 21), "春分の日"),
                new JapanHoliday(LocalDate.of(2026, 4, 29), "昭和の日"),
                new JapanHoliday(LocalDate.of(2026, 5, 3), "憲法記念日"),
                new JapanHoliday(LocalDate.of(2026, 5, 4), "みどりの日"),
                new JapanHoliday(LocalDate.of(2026, 5, 5), "こどもの日"),
                new JapanHoliday(LocalDate.of(2026, 7, 20), "海の日"),
                new JapanHoliday(LocalDate.of(2026, 8, 11), "山の日"),
                new JapanHoliday(LocalDate.of(2026, 9, 21), "敬老の日"),
                new JapanHoliday(LocalDate.of(2026, 9, 22), "国民の休日"),
                new JapanHoliday(LocalDate.of(2026, 9, 23), "秋分の日"),
                new JapanHoliday(LocalDate.of(2026, 10, 12), "スポーツの日"),
                new JapanHoliday(LocalDate.of(2026, 11, 3), "文化の日"),
                new JapanHoliday(LocalDate.of(2026, 11, 23), "勤労感謝の日")
            ));
        }
    }
}