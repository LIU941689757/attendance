package com.liuyuxi.attendance.record;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 20250815  补卡记录数据访问接口
 */
public interface AttendanceCorrectionRepository extends JpaRepository<AttendanceCorrection, Long> {
    
    /**
     * 20251101  查询指定状态的补卡申请
     * 
     * @param status 20251101  审批状态
     * @return       20251101  申请列表
     */
    List<AttendanceCorrection> findByStatus(String status);
}
