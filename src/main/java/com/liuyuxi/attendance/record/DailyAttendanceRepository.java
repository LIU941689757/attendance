package com.liuyuxi.attendance.record;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 20250510  每日考勤数据访问接口
 * 20250510  负责对 daily_attendance 表进行查询，支持按日期范围检索
 */
public interface DailyAttendanceRepository extends JpaRepository<DailyAttendance, Long> {
    
    /**
     * 20250510  查询用户指定日期范围内的考勤记录
     * 
     * @param userId    20250510  用户ID
     * @param startDate 20250510  开始日期
     * @param endDate   20250510  结束日期
     * @return          20250510  考勤记录列表
     */
    List<DailyAttendance> findByUserIdAndDateBetween(Long userId, LocalDate startDate, LocalDate endDate);
    
    /**
     * 20250510  查询用户特定日期的考勤记录
     * 
     * @param user 20250510  用户对象
     * @param date 20250510  日期
     * @return     20250510  可能存在的考勤记录
     */
    Optional<DailyAttendance> findByUserAndDate(com.liuyuxi.attendance.user.User user, LocalDate date);
}
