package com.liuyuxi.attendance.notification;

import com.liuyuxi.attendance.user.User;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDateTime;

/**
 * 20250920  系统通知实体
 * 20250920  用于存储发送给用户的系统消息，如密码重置提醒、系统公告等
 */
@Entity
@Table(name = "system_notifications")
public class SystemNotification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 20250920  接收通知的用户
     * 20250920  使用懒加载，并通过JsonIgnore避免序列化时无限递归
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    /**
     * 20250920  通知内容
     */
    @Column(nullable = false)
    private String content;

    /**
     * 20250920  通知类型
     * 20250920  例如: "PASSWORD_RESET" (密码重置), "SYSTEM_ALERT" (系统警告)
     */
    @Column(nullable = false)
    private String type; 

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /**
     * 20250920  是否已读
     */
    @Column(name = "is_read", nullable = false)
    private boolean isRead = false;

    public SystemNotification() {}

    public SystemNotification(User user, String content, String type) {
        this.user = user;
        this.content = content;
        this.type = type;
        this.createdAt = LocalDateTime.now();
    }

    // --- Getter 和 Setter 方法 ---
    public Long getId() { return id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }
}
