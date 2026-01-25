package com.liuyuxi.attendance.admin;

import com.liuyuxi.attendance.record.AttendanceCorrection;
import com.liuyuxi.attendance.record.AttendanceCorrectionRepository;
import com.liuyuxi.attendance.service.StatusCalculationService;
import com.liuyuxi.attendance.clock.ClockController;

import com.liuyuxi.attendance.user.User;
import com.liuyuxi.attendance.user.UserRepository;
import com.liuyuxi.attendance.record.DailyAttendance;
import com.liuyuxi.attendance.record.DailyAttendanceRepository;
import com.liuyuxi.attendance.record.LeaveApplication;
import com.liuyuxi.attendance.record.LeaveApplicationRepository;
import com.liuyuxi.attendance.notification.SystemNotification;
import com.liuyuxi.attendance.notification.SystemNotificationRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 管理员控制器
 *
 * 这个类专门用于处理系统管理员的相关操作。
 * 主要职责包括：
 * 1. 用户管理：查看用户列表、修改用户信息、重置密码。
 * 2. 考勤管理：查看指定用户的考勤记录。
 * 3. 审批管理：处理员工的请假申请和补卡申请（批准或拒绝）。
 */
@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "http://localhost:5173")
public class AdminController {

    // 注入各个数据仓库和服务，用于访问数据库和执行业务逻辑
    private final UserRepository userRepository;
    private final DailyAttendanceRepository dailyAttendanceRepository;
    private final LeaveApplicationRepository leaveApplicationRepository;
    private final SystemNotificationRepository systemNotificationRepository;
    private final AttendanceCorrectionRepository correctionRepository;
    private final StatusCalculationService statusService;
    private final ClockController clockController; // 复用 ClockController 中的一些计算逻辑

    // 构造函数注入依赖
    public AdminController(UserRepository userRepository, 
                           DailyAttendanceRepository dailyAttendanceRepository,
                           LeaveApplicationRepository leaveApplicationRepository,
                           SystemNotificationRepository systemNotificationRepository,
                           AttendanceCorrectionRepository correctionRepository,
                           StatusCalculationService statusService,
                           ClockController clockController) {
        this.userRepository = userRepository;
        this.dailyAttendanceRepository = dailyAttendanceRepository;
        this.leaveApplicationRepository = leaveApplicationRepository;
        this.systemNotificationRepository = systemNotificationRepository;
        this.correctionRepository = correctionRepository;
        this.statusService = statusService;
        this.clockController = clockController;
    }

    /**
     * 获取所有用户列表
     *
     * 用于在管理员后台展示系统中的所有注册用户。
     *
     * @return 包含所有用户信息的列表
     */
    @GetMapping("/users")
    public List<User> getAllUsers() {
        // 直接从数据库查询所有用户并返回
        // 注意：User 实体类中通常配置了 @JsonIgnore 来隐藏密码字段，所以直接返回是安全的
        return userRepository.findAll();
    }

    /**
     * 获取指定用户的月度考勤记录
     *
     * 管理员可以查看某个员工在特定月份的每日考勤详情。
     *
     * @param userId 目标用户的ID
     * @param year   年份（例如 2025）
     * @param month  月份（1-12）
     * @return 该用户在该月份的所有每日考勤记录
     */
    @GetMapping("/users/{userId}/attendance")
    public List<DailyAttendance> getUserAttendance(
            @PathVariable Long userId,
            @RequestParam int year,
            @RequestParam int month) {
        
        // 构造该月份的起始日期和结束日期
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate start = yearMonth.atDay(1); // 该月第1天
        LocalDate end = yearMonth.atEndOfMonth(); // 该月最后1天
        
        // 查询该时间范围内的所有记录
        return dailyAttendanceRepository.findByUserIdAndDateBetween(userId, start, end);
    }

    /**
     * 获取指定用户的请假记录
     *
     * @param userId 用户ID
     * @return 该用户的所有请假申请列表，按日期倒序排列
     */
    @GetMapping("/users/{userId}/leaves")
    public List<LeaveApplication> getUserLeaves(@PathVariable Long userId) {
        return leaveApplicationRepository.findByUserIdOrderByDateDesc(userId);
    }

    /**
     * 获取所有待审批的请假申请
     *
     * 用于管理员在审批页面查看需要处理的请假请求。
     *
     * @return 状态为 PENDING (待审批) 的请假申请列表
     */
    @GetMapping("/leaves/pending")
    public List<LeaveApplication> getPendingLeaves() {
        return leaveApplicationRepository.findByStatusOrderByCreatedAtDesc("PENDING");
    }

    /**
     * 获取已取消的请假申请
     *
     * 员工如果取消了请假，管理员可以在此查看记录。
     *
     * @return 状态为 CANCELLED (已取消) 的请假申请列表
     */
    @GetMapping("/leaves/cancelled")
    public List<LeaveApplication> getCancelledLeaves() {
        return leaveApplicationRepository.findByStatusOrderByCreatedAtDesc("CANCELLED");
    }

    /**
     * 删除（确认）已取消的请假申请
     *
     * 当管理员查看完已取消的申请后，可以将其从列表中移除（物理删除）。
     *
     * @param id 请假申请的ID
     * @return 操作结果
     */
    @DeleteMapping("/leaves/{id}")
    public ResponseEntity<Map<String, Object>> deleteLeaveApplication(@PathVariable Long id) {
        leaveApplicationRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("success", true));
    }

    /**
     * 删除所有请假记录
     *
     * 危险操作：清空所有请假历史。通常仅用于测试或系统重置。
     *
     * @return 操作结果
     */
    @DeleteMapping("/leaves/all")
    public ResponseEntity<Map<String, Object>> deleteAllLeaves() {
        leaveApplicationRepository.deleteAll();
        return ResponseEntity.ok(Map.of("success", true, "message", "所有请假记录已删除"));
    }

    /**
     * 批准请假申请
     *
     * @param id 请假申请ID
     * @return 审批结果
     */
    @PostMapping("/leaves/{id}/approve")
    public ResponseEntity<Map<String, Object>> approveLeave(@PathVariable Long id) {
        return processLeave(id, "APPROVED");
    }

    /**
     * 拒绝请假申请
     *
     * @param id 请假申请ID
     * @return 审批结果
     */
    @PostMapping("/leaves/{id}/reject")
    public ResponseEntity<Map<String, Object>> rejectLeave(@PathVariable Long id) {
        return processLeave(id, "REJECTED");
    }

    /**
     * 处理请假申请的核心逻辑（批准或拒绝）
     *
     * @param id     请假申请ID
     * @param status 目标状态 (APPROVED 或 REJECTED)
     * @return 响应实体
     */
    private ResponseEntity<Map<String, Object>> processLeave(Long id, String status) {
        // 1. 查找申请记录
        Optional<LeaveApplication> appOpt = leaveApplicationRepository.findById(id);
        if (appOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "申请不存在"));
        }

        // 2. 更新申请状态
        LeaveApplication app = appOpt.get();
        app.setStatus(status);
        app.setReviewedAt(java.time.LocalDateTime.now());
        leaveApplicationRepository.save(app);

        // 3. 如果是批准请假，需要同步更新考勤表 (DailyAttendance)
        if ("APPROVED".equals(status)) {
            User user = app.getUser();
            LocalDate date = app.getDate();

            // 查找当天的考勤记录，如果不存在则创建一条新的
            DailyAttendance daily = dailyAttendanceRepository.findByUserAndDate(user, date)
                    .orElseGet(() -> {
                        DailyAttendance da = new DailyAttendance();
                        da.setUser(user);
                        da.setDate(date);
                        return da;
                    });

            // 将当天的状态修改为 "Leave" (请假)
            daily.setStatus("Leave");
            daily.setCorrectionReason("请假: " + app.getType() + (app.getReason() != null ? " - " + app.getReason() : ""));
            daily.setIsModified(true); // 标记为人工修改过
            dailyAttendanceRepository.save(daily);
        }

        return ResponseEntity.ok(Map.of("success", true, "message", "操作成功"));
    }

    /**
     * 获取待审批的补卡申请
     *
     * 员工忘记打卡时会提交补卡申请，管理员需在此审批。
     *
     * @return 状态为 PENDING 的补卡申请列表
     */
    @GetMapping("/corrections/pending")
    public List<AttendanceCorrection> getPendingCorrections() {
        return correctionRepository.findByStatus("PENDING");
    }

    /**
     * 批准补卡申请
     *
     * @param id 补卡申请ID
     * @return 审批结果
     */
    @PostMapping("/corrections/{id}/approve")
    public ResponseEntity<Map<String, Object>> approveCorrection(@PathVariable Long id) {
        return processCorrection(id, "APPROVED");
    }

    /**
     * 拒绝补卡申请
     *
     * @param id 补卡申请ID
     * @return 审批结果
     */
    @PostMapping("/corrections/{id}/reject")
    public ResponseEntity<Map<String, Object>> rejectCorrection(@PathVariable Long id) {
        return processCorrection(id, "REJECTED");
    }

    /**
     * 处理补卡申请的核心逻辑
     *
     * @param id     补卡申请ID
     * @param status 目标状态
     * @return 响应实体
     */
    private ResponseEntity<Map<String, Object>> processCorrection(Long id, String status) {
        // 1. 查找补卡申请
        Optional<AttendanceCorrection> opt = correctionRepository.findById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "申请不存在"));
        }

        // 2. 更新申请状态
        AttendanceCorrection correction = opt.get();
        correction.setStatus(status);
        correction.setReviewedAt(java.time.Instant.now());
        correctionRepository.save(correction);

        // 3. 如果批准，需要将修正后的时间应用到每日考勤记录中
        if ("APPROVED".equals(status)) {
            DailyAttendance daily = correction.getDailyAttendance();
            
            // 更新打卡时间
            daily.setCheckIn(correction.getNewCheckIn());
            daily.setCheckOut(correction.getNewCheckOut());
            daily.setIsModified(true);
            daily.setCorrectionReason(correction.getReason());

            // 4. 重新计算当天的考勤状态（如是否迟到、早退）
            User user = daily.getUser();
            LocalDate date = daily.getDate();
            String newStatus = statusService.calculateStatus(user, date, daily.getCheckIn(), daily.getCheckOut());
            daily.setStatus("Corrected" + newStatus); // 添加 Corrected 前缀表示已被修正

            // 5. 重新计算工时
            // 这里为了方便，直接调用 ClockController 的逻辑或简单的计算逻辑
            if (daily.getCheckIn() != null && daily.getCheckOut() != null) {
                 int mins = clockController.computeWorkedMinutes(user, date, daily.getCheckIn(), daily.getCheckOut());
                 daily.setWorkTimeMinutes(mins);
            } else {
                 daily.setWorkTimeMinutes(0);
            }

            dailyAttendanceRepository.save(daily);
        }

        return ResponseEntity.ok(Map.of("success", true, "message", "操作成功"));
    }

    /**
     * 重置用户密码
     *
     * 当用户忘记密码时，管理员可以强制重置密码。
     *
     * @param id   用户ID
     * @param body 请求体，包含新密码 (key: "password")
     * @return 操作结果
     */
    @PostMapping("/users/{id}/reset-password")
    public ResponseEntity<Map<String, Object>> resetPassword(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String newPassword = body.get("password");
        
        // 基本校验
        if (newPassword == null || newPassword.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "密码不能为空"));
        }
        if (newPassword.length() < 8) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "密码长度不能少于8位"));
        }

        // 查找用户
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "用户不存在"));
        }

        // 更新密码
        User user = userOpt.get();
        user.setPassword(newPassword);
        userRepository.save(user);

        // 发送系统通知给用户
        SystemNotification notification = new SystemNotification(
            user,
            "您的账号密码已被管理员重置，请尽快修改。",
            "PASSWORD_RESET"
        );
        systemNotificationRepository.save(notification);

        return ResponseEntity.ok(Map.of("success", true, "message", "密码重置成功"));
    }

    /**
     * 管理员更新用户信息
     *
     * 允许管理员修改用户的个人资料、工号、部门以及考勤设置（如上下班时间）。
     *
     * @param id      用户ID
     * @param request 包含更新字段的 Map
     * @return 更新结果
     */
    @PutMapping("/users/{id}")
    public ResponseEntity<Map<String, Object>> updateUser(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        StringBuilder changes = new StringBuilder();

        // 逐个检查字段是否需要更新，并记录变更日志
        
        // --- 基础信息 ---
        if (request.containsKey("fullName")) {
            String newVal = (String) request.get("fullName");
            if (newVal != null && !newVal.equals(user.getFullName())) {
                user.setFullName(newVal);
                changes.append("姓名 ");
            }
        }
        if (request.containsKey("department")) {
            String newVal = (String) request.get("department");
            if (newVal != null && !newVal.equals(user.getDepartment())) {
                user.setDepartment(newVal);
                changes.append("部门 ");
            }
        }
        if (request.containsKey("position")) {
            String newVal = (String) request.get("position");
            if (newVal != null && !newVal.equals(user.getPosition())) {
                user.setPosition(newVal);
                changes.append("职位 ");
            }
        }
        if (request.containsKey("employeeId")) {
            String newVal = (String) request.get("employeeId");
            if (newVal != null && !newVal.equals(user.getEmployeeId())) {
                user.setEmployeeId(newVal);
                changes.append("工号 ");
            }
        }
        if (request.containsKey("email")) {
            String newVal = (String) request.get("email");
            if (newVal != null && !newVal.equals(user.getEmail())) {
                user.setEmail(newVal);
                changes.append("邮箱 ");
            }
        }
        if (request.containsKey("phone")) {
            String newVal = (String) request.get("phone");
            if (newVal != null && !newVal.equals(user.getPhone())) {
                user.setPhone(newVal);
                changes.append("电话 ");
            }
        }
        
        // --- 考勤设置 ---
        if (request.containsKey("monthlyWorkTimeLimit")) {
            Integer newVal = request.get("monthlyWorkTimeLimit") != null ? ((Number) request.get("monthlyWorkTimeLimit")).intValue() : null;
            if (newVal != null && !newVal.equals(user.getMonthlyWorkTimeLimit())) {
                user.setMonthlyWorkTimeLimit(newVal);
                changes.append("工时限制 ");
            }
        }
        if (request.containsKey("workStartTime")) {
            String newVal = (String) request.get("workStartTime");
            if (newVal != null) {
                java.time.LocalTime time = java.time.LocalTime.parse(newVal);
                if (!time.equals(user.getWorkStartTime())) {
                    user.setWorkStartTime(time);
                    changes.append("上班时间 ");
                }
            }
        }
        if (request.containsKey("workEndTime")) {
            String newVal = (String) request.get("workEndTime");
            if (newVal != null) {
                java.time.LocalTime time = java.time.LocalTime.parse(newVal);
                if (!time.equals(user.getWorkEndTime())) {
                    user.setWorkEndTime(time);
                    changes.append("下班时间 ");
                }
            }
        }
        if (request.containsKey("restStartTime")) {
            String newVal = (String) request.get("restStartTime");
            if (newVal != null) {
                java.time.LocalTime time = java.time.LocalTime.parse(newVal);
                if (!time.equals(user.getRestStartTime())) {
                    user.setRestStartTime(time);
                    changes.append("午休开始 ");
                }
            }
        }
        if (request.containsKey("restEndTime")) {
            String newVal = (String) request.get("restEndTime");
            if (newVal != null) {
                java.time.LocalTime time = java.time.LocalTime.parse(newVal);
                if (!time.equals(user.getRestEndTime())) {
                    user.setRestEndTime(time);
                    changes.append("午休结束 ");
                }
            }
        }

        // 如果有任何变更，保存用户并发送通知
        if (changes.length() > 0) {
            userRepository.save(user);
            
            // 通知用户其资料已被修改
            SystemNotification notification = new SystemNotification(
                user,
                "管理员修改了您的个人信息: " + changes.toString(),
                "PROFILE_UPDATE"
            );
            systemNotificationRepository.save(notification);
            
            return ResponseEntity.ok(Map.of("success", true, "message", "用户信息更新成功"));
        } else {
            return ResponseEntity.ok(Map.of("success", true, "message", "未检测到变更"));
        }
    }
}
