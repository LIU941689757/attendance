package com.liuyuxi.attendance.record;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "attendance_corrections")
public class AttendanceCorrection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "daily_attendance_id")
    private DailyAttendance dailyAttendance;

    private Instant originalCheckIn;
    private Instant newCheckIn;
    private Instant originalCheckOut;
    private Instant newCheckOut;
    private String reason;
    private Long operatorId;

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
}
