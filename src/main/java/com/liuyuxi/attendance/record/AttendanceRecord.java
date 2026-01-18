package com.liuyuxi.attendance.record;

import com.liuyuxi.attendance.user.User;
import jakarta.persistence.*;
import java.time.Instant;

/**
 * 原始打卡记录实体
 * 记录每一次打卡操作的流水，不可篡改，作为审计依据
 */
@Entity
@Table(name = "attendance_records")
public class AttendanceRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "record_seq")
    @SequenceGenerator(name = "record_seq", sequenceName = "record_seq", allocationSize = 1)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /**
     * 打卡时间戳 (UTC)
     * 使用服务器时间，防止客户端作弊
     */
    @Column(nullable = false)
    private Instant timestamp;

    /**
     * 打卡类型 (IN/OUT)
     */
    @Column(nullable = false, length = 10)
    @Enumerated(EnumType.STRING)
    private PunchType type;

    /**
     * 打卡来源 (WEB/MOBILE)
     */
    @Column(length = 20)
    private String source = "WEB";

    protected AttendanceRecord() {  // JPA 需要无参构造
    }

    public AttendanceRecord(User user, PunchType type) {
        this.user = user;
        this.type = type;
        this.timestamp = Instant.now(); // 强制使用当前服务器时间
        this.source = "WEB";
    }

    // --- Getters ---
    
    public Long getId() { return id; }
    public User getUser() { return user; }
    public Instant getTimestamp() { return timestamp; }
    public PunchType getType() { return type; }
    public String getSource() { return source; }
}