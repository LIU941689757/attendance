package com.liuyuxi.attendance.record;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 每日考勤仓库接口 (Daily Attendance Repository)
 * <p>
 * 提供对 {@link DailyAttendance} 实体的数据库访问能力。
 * 包含了根据用户和日期范围查询考勤记录的方法。
 * </p>
 */
public interface DailyAttendanceRepository extends JpaRepository<DailyAttendance, Long> {
    
    /**
     * 查询用户在指定日期范围内的所有考勤记录
     * <p>
     * SQL 映射: <code>SELECT * FROM daily_attendance WHERE user_id = ? AND date BETWEEN ? AND ?</code>
     * </p>
     * 
     * @param userId    用户ID
     * @param startDate 开始日期（包含）
     * @param endDate   结束日期（包含）
     * @return          该时间段内的考勤记录列表
     */
    List<DailyAttendance> findByUserIdAndDateBetween(Long userId, LocalDate startDate, LocalDate endDate);
    
    /**
     * 查询用户在特定日期的考勤记录
     * <p>
     * 用于获取某人某天的具体考勤情况。
     * </p>
     * 
     * @param user 用户实体对象
     * @param date 指定日期
     * @return     包含考勤记录的 Optional 对象
     */
    Optional<DailyAttendance> findByUserAndDate(com.liuyuxi.attendance.user.User user, LocalDate date);
}
