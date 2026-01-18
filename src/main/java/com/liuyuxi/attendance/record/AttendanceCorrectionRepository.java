package com.liuyuxi.attendance.record;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 20250815  补卡记录数据访问接口
 */
public interface AttendanceCorrectionRepository extends JpaRepository<AttendanceCorrection, Long> {
}
