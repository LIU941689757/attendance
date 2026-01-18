package com.liuyuxi.attendance.record;

import com.liuyuxi.attendance.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.Instant;
import java.util.List;

/**
 * 20250505  原始打卡记录数据访问接口
 * 20250505  负责对 attendance_records 表进行 CRUD 操作
 */
@Repository
public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, Long> {

    /**
     * 20250505  查询指定用户在某个时间段内的所有打卡记录
     * 
     * @param user  20250505  用户对象
     * @param start 20250505  开始时间 (UTC)
     * @param end   20250505  结束时间 (UTC)
     * @return      20250505  按时间升序排列的打卡记录列表
     */
    List<AttendanceRecord> findByUserAndTimestampBetweenOrderByTimestampAsc(
            User user, Instant start, Instant end);
}