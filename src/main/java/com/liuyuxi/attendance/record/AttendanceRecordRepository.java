package com.liuyuxi.attendance.record;

import com.liuyuxi.attendance.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.Instant;
import java.util.List;

@Repository  // Spring 自动实现
public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, Long> {

    // 根据用户和时间范围查找记录（后面统计会用）
    List<AttendanceRecord> findByUserAndTimestampBetweenOrderByTimestampAsc(
            User user, Instant start, Instant end);
}