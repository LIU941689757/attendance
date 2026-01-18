package com.liuyuxi.attendance.record;

import com.liuyuxi.attendance.user.User;
import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

/**
 * 20250510  每日考勤汇总实体
 * 20250510  按"人+天"维度聚合打卡记录，用于展示和统计
 * 20250510  包含当天的最早签到、最晚签退、工作时长和最终状态
 */
@Entity
@Table(name = "daily_attendance")
public class DailyAttendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    /**
     * 20250510  考勤日期
     */
    private LocalDate date;

    /**
     * 20250510  最早签到时间 (UTC)
     */
    private Instant checkIn;

    /**
     * 20250510  最晚签退时间 (UTC)
     */
    private Instant checkOut;

    /**
     * 20250510  考勤状态 (Normal, Late, Early, Absent, etc.)
     */
    private String status;

    /**
     * 20250510  当日工时 (分钟)
     */
    private Integer workTimeMinutes;

    /**
     * 20250510  是否被修正过 (补卡/人工修改)
     */
    private Boolean isModified;

    /**
     * 20250510  修正原因 / 请假原因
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
