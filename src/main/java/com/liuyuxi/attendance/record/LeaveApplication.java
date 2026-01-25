package com.liuyuxi.attendance.record;

import com.liuyuxi.attendance.user.User;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 请假申请实体 (Leave Application Entity)
 * <p>
 * 映射 "leave_applications" 表。
 * 用于记录用户提交的请假请求（如病假、年假），以及管理员的审批状态。
 * </p>
 */
@Entity
@Table(name = "leave_applications")
public class LeaveApplication {

    /**
     * 申请ID (Primary Key)
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 申请人 (Applicant)
     * <p>
     * 关联提交该申请的用户。
     * nullable = false: 必须有关联用户。
     * </p>
     */
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /**
     * 请假日期 (Leave Date)
     * <p>
     * 申请请假的具体日期。
     * </p>
     */
    @Column(nullable = false)
    private LocalDate date;

    /**
     * 请假类型 (Leave Type)
     * <p>
     * 例如: "sick" (病假), "annual" (年假), "personal" (事假), "remote" (远程办公) 等。
     * </p>
     */
    @Column(nullable = false, length = 20)
    private String type;

    /**
     * 请假理由 (Reason)
     * <p>
     * 用户填写的具体请假说明。
     * </p>
     */
    @Column(length = 255)
    private String reason;

    /**
     * 审批状态 (Status)
     * <p>
     * 当前申请的处理状态。
     * 可能的值: "PENDING"(待审批), "APPROVED"(已批准), "REJECTED"(已拒绝)。
     * 默认为 "PENDING"。
     * </p>
     */
    @Column(nullable = false, length = 20)
    private String status = "PENDING";

    /**
     * 申请提交时间 (Created At)
     */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    /**
     * 审批时间 (Reviewed At)
     * <p>
     * 管理员进行批准或拒绝操作的时间。
     * </p>
     */
    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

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

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
    }
}
