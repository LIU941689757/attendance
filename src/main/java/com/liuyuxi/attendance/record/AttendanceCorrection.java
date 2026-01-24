package com.liuyuxi.attendance.record;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * 20250815  考勤补卡记录实体
 * 20250815  记录用户对考勤数据的修改申请和结果，用于追踪变更历史
 */
@Entity
@Table(name = "attendance_corrections")
public class AttendanceCorrection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 20250815  关联的每日考勤记录
     */
    @ManyToOne
    @JoinColumn(name = "daily_attendance_id")
    private DailyAttendance dailyAttendance;

    /**
     * 20250815  修改前的签到时间
     */
    private Instant originalCheckIn;
    
    /**
     * 20250815  修改后的签到时间
     */
    private Instant newCheckIn;
    
    /**
     * 20250815  修改前的签退时间
     */
    private Instant originalCheckOut;
    
    /**
     * 20250815  修改后的签退时间
     */
    private Instant newCheckOut;
    
    /**
     * 20250815  修改/补卡原因
     */
    private String reason;
    
    /**
     * 20250815  操作人ID (通常是用户自己或管理员)
     */
    private Long operatorId;

    /**
     * 20251101  审批状态: PENDING, APPROVED, REJECTED
     */
    @Column(nullable = false, length = 20)
    private String status = "PENDING";

    /**
     * 20251101  审批时间
     */
    private Instant reviewedAt;

    // --- Getter 和 Setter 方法 ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public DailyAttendance getDailyAttendance() {
        return dailyAttendance;
    }

    public void setDailyAttendance(DailyAttendance dailyAttendance) {
        this.dailyAttendance = dailyAttendance;
    }

    public Instant getOriginalCheckIn() {
        return originalCheckIn;
    }

    public void setOriginalCheckIn(Instant originalCheckIn) {
        this.originalCheckIn = originalCheckIn;
    }

    public Instant getNewCheckIn() {
        return newCheckIn;
    }

    public void setNewCheckIn(Instant newCheckIn) {
        this.newCheckIn = newCheckIn;
    }

    public Instant getOriginalCheckOut() {
        return originalCheckOut;
    }

    public void setOriginalCheckOut(Instant originalCheckOut) {
        this.originalCheckOut = originalCheckOut;
    }

    public Instant getNewCheckOut() {
        return newCheckOut;
    }

    public void setNewCheckOut(Instant newCheckOut) {
        this.newCheckOut = newCheckOut;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Long getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(Long operatorId) {
        this.operatorId = operatorId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Instant getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(Instant reviewedAt) {
        this.reviewedAt = reviewedAt;
    }
}
