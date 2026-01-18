package com.liuyuxi.attendance.notification;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/**
 * 20250920  系统通知数据访问接口
 */
public interface SystemNotificationRepository extends JpaRepository<SystemNotification, Long> {
    
    /**
     * 20250920  查找用户未读的通知，按创建时间倒序排列
     * 
     * @param userId 20250920  用户ID
     * @return       20250920  未读通知列表
     */
    List<SystemNotification> findByUserIdAndIsReadFalseOrderByCreatedAtDesc(Long userId);
}
