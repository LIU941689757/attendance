package com.liuyuxi.attendance.record;

import com.liuyuxi.attendance.user.User;
import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

/**
 * 每日考勤实体 (Daily Attendance Entity)
 * <p>
 * 映射 "daily_attendance" 表。
 * 该类代表用户每一天的考勤汇总记录，是考勤系统的核心数据。
 * 它按 "用户 + 日期" 的维度，聚合了当天的最早签到、最晚签退、工作时长以及最终的考勤状态。
 * </p>
 */
@Entity
@Table(name = "daily_attendance")
public class DailyAttendance {

    /**
     * 主键 ID
     * <p>
     * @GeneratedValue(strategy = GenerationType.IDENTITY): 
     * 使用数据库自增列 (Auto Increment) 生成主键，适用于 MySQL 等数据库。
     * </p>
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 关联用户 (User)
     * <p>
     * @ManyToOne: 多对一关系，多个考勤记录属于同一个用户。
     * @JoinColumn: 指定外键列名为 "user_id"。
     * </p>
     */
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    /**
     * 考勤日期 (Date)
     * <p>
     * 记录这是哪一天的考勤。
     * </p>
     */
    private LocalDate date;

    /**
     * 最早签到时间 (Check-In Time)
     * <p>
     * 当天最早的一次打卡时间（UTC 时间戳）。
     * </p>
     */
    private Instant checkIn;

    /**
     * 最晚签退时间 (Check-Out Time)
     * <p>
     * 当天最晚的一次打卡时间（UTC 时间戳）。
     * </p>
     */
    private Instant checkOut;

    /**
     * 考勤状态 (Status)
     * <p>
     * 记录当天的最终考勤结果，例如：
     * "Normal" (正常), "Late" (迟到), "Early" (早退), "Absent" (缺勤) 等。
     * </p>
     */
    private String status;

    /**
     * 工作时长 (Work Time in Minutes)
     * <p>
     * 当天实际工作的总分钟数。
     * </p>
     */
    private Integer workTimeMinutes;

    /**
     * 是否被修正 (Is Modified)
     * <p>
     * 标记该记录是否经过人工修改（如补卡申请通过、管理员修改）。
     * true 表示已修正，false 表示原始记录。
     * </p>
     */
    private Boolean isModified;

    /**
     * 修正原因 (Correction Reason)
     * <p>
     * 如果记录被修改，此处存储修改原因或关联的请假原因。
     * </p>
     */
    private String correctionReason;

    // --- Getter 和 Setter 方法 ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Instant getCheckIn() {
        return checkIn;
    }

    public void setCheckIn(Instant checkIn) {
        this.checkIn = checkIn;
    }

    public Instant getCheckOut() {
        return checkOut;
    }

    public void setCheckOut(Instant checkOut) {
        this.checkOut = checkOut;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getWorkTimeMinutes() {
        return workTimeMinutes;
    }

    public void setWorkTimeMinutes(Integer workTimeMinutes) {
        this.workTimeMinutes = workTimeMinutes;
    }

    public Boolean getIsModified() {
        return isModified;
    }

    public void setIsModified(Boolean isModified) {
        this.isModified = isModified;
    }

    public String getCorrectionReason() {
        return correctionReason;
    }

    public void setCorrectionReason(String correctionReason) {
        this.correctionReason = correctionReason;
    }
}
