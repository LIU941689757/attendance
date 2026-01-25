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
 * 数据初始化器
 *
 * 这是一个配置类，在 Spring Boot 应用启动时自动执行。
 * 它的主要作用是检查并初始化系统运行所需的必要数据，例如：
 * 1. 默认的管理员账号。
 * 2. 系统页面权限配置。
 * 3. 基础配置参数（如版本号）。
 * 4. 节假日数据（用于考勤计算）。
 */
@Configuration
public class DataInitializer {

    /**
     * 初始化应用数据
     *
     * 该方法返回一个 CommandLineRunner，Spring Boot 会在启动完成后调用它。
     *
     * @param userRepository            用户数据仓库
     * @param configRepository          系统配置仓库
     * @param dailyAttendanceRepository 每日考勤仓库
     * @param holidayRepository         节假日仓库
     * @param pageRepository            页面权限仓库
     * @return 包含初始化逻辑的 CommandLineRunner 对象
     */
    @Bean
    public CommandLineRunner initData(UserRepository userRepository, 
                                    SystemConfigRepository configRepository,
                                    DailyAttendanceRepository dailyAttendanceRepository,
                                    JapanHolidayRepository holidayRepository,
                                    SysPageRepository pageRepository) {
        return args -> {
            // 1. 初始化系统页面权限
            // 如果数据库中没有页面权限定义，则创建默认的页面列表
            initPages(pageRepository);

            // 2. 初始化管理员账号
            // 检查是否存在用户名为 "LIUYUXI" 的超级管理员，如果不存在则创建
            User admin = userRepository.findByUsername("LIUYUXI")
                    .orElseGet(() -> {
                        User newUser = new User("LIUYUXI", "1"); // 默认密码 "1"
                        newUser.setRole("ADMIN");
                        newUser.setEmployeeId("001");
                        newUser.setFullName("刘禹希");
                        newUser.setPosition("系统管理员");
                        newUser.setDepartment("研发部");
                        return userRepository.save(newUser);
                    });
            
            // 确保管理员拥有所有页面的访问权限
            if (admin.getAccessiblePages().isEmpty()) {
                // 目前仅赋予 admin 页面权限作为示例
                admin.getAccessiblePages().add(pageRepository.findByCode("admin").orElseThrow());
                // 如果需要赋予所有权限，可以使用 pageRepository.findAll()
                
                // 补全工号信息
                if (admin.getEmployeeId() == null) {
                    admin.setEmployeeId("EMP001");
                }
                userRepository.save(admin);
            }
            
            // 3. 初始化或更新系统版本号
            // 确保数据库中的版本号与代码中的版本一致，方便前端版本检查
            SystemConfig versionConfig = configRepository.findById("app_version")
                    .orElse(new SystemConfig("app_version", "1.0.26.2"));
            versionConfig.setConfigValue("1.0.26.2"); // 强制更新为最新版本
            configRepository.save(versionConfig);

            // 4. 初始化节假日数据
            // 检查 2026 年的节假日是否已导入，未导入则进行初始化
            initHolidays(holidayRepository);

            // 5. 修复旧用户的缺失数据
            // 遍历所有用户，为没有权限配置的用户赋予默认权限，为没有工号的用户生成工号
            userRepository.findAll().forEach(u -> {
                boolean changed = false;
                // 为非管理员用户添加默认的页面访问权限
                if (!"ADMIN".equals(u.getRole()) && u.getAccessiblePages().isEmpty()) {
                    u.getAccessiblePages().add(pageRepository.findByCode("home").orElseThrow());
                    u.getAccessiblePages().add(pageRepository.findByCode("records").orElseThrow());
                    u.getAccessiblePages().add(pageRepository.findByCode("settings").orElseThrow());
                    u.getAccessiblePages().add(pageRepository.findByCode("year_view").orElseThrow());
                    changed = true;
                }
                
                // 补全缺失的工号
                if (u.getEmployeeId() == null) {
                    u.setEmployeeId(String.format("EMP%03d", u.getId()));
                    changed = true;
                }
                
                if (changed) {
                    userRepository.save(u);
                }
            });

            System.out.println("=== 系统初始化完成 ===");
            System.out.println("测试账号: admin (ID: " + admin.getId() + ")");
        };
    }

    /**
     * 初始化页面权限数据
     *
     * @param pageRepository 页面权限仓库
     */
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
     * 初始化节假日数据
     *
     * 这里硬编码了 2026 年日本的法定节假日。
     * 在实际生产环境中，建议通过外部 API 同步或后台管理界面维护。
     *
     * @param holidayRepository 节假日仓库
     */
    private void initHolidays(JapanHolidayRepository holidayRepository) {
        LocalDate checkDate = LocalDate.of(2026, 1, 1);
        // 简单检查某一天是否存在，避免重复插入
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
