package com.liuyuxi.attendance.record;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/**
 * 20250701  请假申请数据访问接口
 */
public interface LeaveApplicationRepository extends JpaRepository<LeaveApplication, Long> {
    
    /**
     * 20250701  查询所有待审批的申请
     * 
     * @param status 20250701  申请状态
     * @return       20250701  申请列表
     */
    List<LeaveApplication> findByStatusOrderByCreatedAtDesc(String status);
    
    /**
     * 20250701  查询某用户的所有申请
     * 
     * @param userId 20250701  用户ID
     * @return       20250701  申请列表
     */
    List<LeaveApplication> findByUserIdOrderByDateDesc(Long userId);

    /**
     * 20250701  根据用户和日期查找申请
     * 
     * @param userId 20250701  用户ID
     * @param date   20250701  日期
     * @return       20250701  申请列表
     */
    List<LeaveApplication> findByUserIdAndDate(Long userId, java.time.LocalDate date);

    /**
     * 20250701  查询某用户特定状态的申请
     * 
     * @param userId 20250701  用户ID
     * @param status 20250701  状态
     * @return       20250701  申请列表
     */
    List<LeaveApplication> findByUserIdAndStatusOrderByDateDesc(Long userId, String status);
}
