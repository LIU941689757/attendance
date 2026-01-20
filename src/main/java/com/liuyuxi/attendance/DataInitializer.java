package com.liuyuxi.attendance;

import com.liuyuxi.attendance.calendar.JapanHoliday;
import com.liuyuxi.attendance.calendar.JapanHolidayRepository;
import com.liuyuxi.attendance.config.SystemConfig;
import com.liuyuxi.attendance.config.SystemConfigRepository;
import com.liuyuxi.attendance.record.DailyAttendance;
import com.liuyuxi.attendance.record.DailyAttendanceRepository;
import com.liuyuxi.attendance.user.User;
import com.liuyuxi.attendance.user.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.*;
import java.util.Arrays;
import java.util.Random;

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
     * @return                          20260118  CommandLineRunner 启动执行逻辑
     */
    @Bean
    public CommandLineRunner initData(UserRepository userRepository, 
                                    SystemConfigRepository configRepository,
                                    DailyAttendanceRepository dailyAttendanceRepository,
                                    JapanHolidayRepository holidayRepository) {
        return args -> {
            // 20260118  1. 初始化管理员账号 (如果不存在)
            // 20260118  默认账号: admin / 123456
            User admin = userRepository.findByUsername("admin")
                    .orElseGet(() -> {
                        User newUser = new User("admin", "123456");
                        newUser.setRole("ADMIN");
                        return userRepository.save(newUser);
                    });
            
            // 20260118  2. 初始化系统版本号
            // 20260118  若数据库中无版本记录，则写入默认版本
            configRepository.findById("app_version")
                    .orElseGet(() -> configRepository.save(new SystemConfig("app_version", "1.0.26.0")));

            // 20260118  3. 初始化节假日数据 (如果 2026 年没有数据)
            initHolidays(holidayRepository);

            // 20260118  4. 生成模拟用户和考勤数据 (如果只有admin用户)
            if (userRepository.count() <= 1) {
                System.out.println("=== 正在生成 10 个模拟用户及考勤记录 ===");
                generateMockData(userRepository, dailyAttendanceRepository);
            }

            System.out.println("=== 系统初始化完成 ===");
            System.out.println("测试账号: admin (ID: " + admin.getId() + ")");
        };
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

    /**
     * 20260118  生成模拟数据
     * 
     * @param userRepository            20260118  用户数据仓库
     * @param dailyAttendanceRepository 20260118  每日考勤仓库
     */
    private void generateMockData(UserRepository userRepository, DailyAttendanceRepository dailyAttendanceRepository) {
        Random random = new Random();
        ZoneId zone = ZoneId.of("Asia/Shanghai");

        for (int i = 1; i <= 10; i++) {
            String username = "user" + i;
            User user = new User(username, "123456");
            user = userRepository.save(user);

            // 20260118  生成 1月1日 到 1月16日 的数据
            LocalDate startDate = LocalDate.of(2026, 1, 1);
            LocalDate endDate = LocalDate.of(2026, 1, 16);

            for (LocalDate date = startDate; date.isBefore(endDate.plusDays(1)); date = date.plusDays(1)) {
                // 20260118  跳过周末
                if (date.getDayOfWeek() == DayOfWeek.SATURDAY || date.getDayOfWeek() == DayOfWeek.SUNDAY) {
                    continue;
                }

                DailyAttendance attendance = new DailyAttendance();
                attendance.setUser(user);
                attendance.setDate(date);

                // 20260118  随机生成打卡情况
                int scenario = random.nextInt(10); // 0-9
                
                if (scenario < 7) { // 20260118  70% 正常
                    // 20260118  08:30 - 08:59
                    LocalDateTime inTime = date.atTime(8, 30 + random.nextInt(30));
                    // 20260118  17:31 - 18:29 (避免 60 分钟越界)
                    LocalDateTime outTime = date.atTime(17, 31 + random.nextInt(29));
                    
                    attendance.setCheckIn(inTime.atZone(zone).toInstant());
                    attendance.setCheckOut(outTime.atZone(zone).toInstant());
                    attendance.setStatus("Normal");
                    attendance.setWorkTimeMinutes((int) Duration.between(inTime, outTime).toMinutes());
                } else if (scenario < 8) { // 20260118  10% 迟到
                    // 20260118  09:01 - 09:59
                    LocalDateTime inTime = date.atTime(9, 1 + random.nextInt(59));
                    // 20260118  17:30 - 17:59
                    LocalDateTime outTime = date.atTime(17, 30 + random.nextInt(30));
                    
                    attendance.setCheckIn(inTime.atZone(zone).toInstant());
                    attendance.setCheckOut(outTime.atZone(zone).toInstant());
                    attendance.setStatus("Late");
                    attendance.setWorkTimeMinutes((int) Duration.between(inTime, outTime).toMinutes());
                } else if (scenario < 9) { // 20260118  10% 早退
                    LocalDateTime inTime = date.atTime(8, 50);
                    // 20260118  16:00 - 17:29 (90分钟跨度) -> 分两段处理防止分钟越界
                    // 20260118  简化：16:00 - 16:59
                    LocalDateTime outTime = date.atTime(16, random.nextInt(60));
                    
                    attendance.setCheckIn(inTime.atZone(zone).toInstant());
                    attendance.setCheckOut(outTime.atZone(zone).toInstant());
                    attendance.setStatus("Early");
                    attendance.setWorkTimeMinutes((int) Duration.between(inTime, outTime).toMinutes());
                } else { // 20260118  10% 缺勤
                     attendance.setStatus("Absent");
                     attendance.setWorkTimeMinutes(0);
                }

                dailyAttendanceRepository.save(attendance);
            }
        }
        System.out.println("模拟数据生成完毕：10个用户，1月1日-16日记录");
    }
}