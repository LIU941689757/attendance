package com.liuyuxi.attendance.record;

import com.liuyuxi.attendance.user.User;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "attendance_records")  // 表名用复数，清晰
public class AttendanceRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "record_seq")
    @SequenceGenerator(name = "record_seq", sequenceName = "record_seq", allocationSize = 1)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)  // 多条记录属于一个用户
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private Instant timestamp;  // 用 Instant 存 UTC 时间，避免时区坑

    @Column(nullable = false, length = 10)
    @Enumerated(EnumType.STRING)  // 存字符串，便于阅读
    private PunchType type;  // IN 或 OUT

    @Column(length = 20)
    private String source = "WEB";  // 打卡来源，后续可扩展 MOBILE/API

    protected AttendanceRecord() {  // JPA 需要无参构造
    }

    public AttendanceRecord(User user, PunchType type) {
        this.user = user;
        this.type = type;
        this.timestamp = Instant.now();
        this.source = "WEB";
    }

    // getter（JPA 和后续使用需要）
    public Long getId() { return id; }
    public User getUser() { return user; }
    public Instant getTimestamp() { return timestamp; }
    public PunchType getType() { return type; }
    public String getSource() { return source; }
}