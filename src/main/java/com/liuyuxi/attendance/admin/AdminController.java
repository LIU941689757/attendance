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
 * 20251001  管理员控制器
 * 20251001  处理管理员相关的请求，如用户列表查询、考勤记录查看、请假审批等
 */
@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "http://localhost:5173")
public class AdminController {

    private final UserRepository userRepository;
    private final DailyAttendanceRepository dailyAttendanceRepository;
    private final LeaveApplicationRepository leaveApplicationRepository;
    private final SystemNotificationRepository systemNotificationRepository;
    private final AttendanceCorrectionRepository correctionRepository;
    private final StatusCalculationService statusService;
    private final ClockController clockController; // Reuse logic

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
     * 20251001  获取所有用户列表
     * 20251001  用于管理员选择要查看的用户
     * 
     * @return 20251001  用户列表
     */
    @GetMapping("/users")
    public List<User> getAllUsers() {
        // 20251001  由于 User 实体已添加 @JsonIgnore 忽略密码，可以直接返回
        // 20251001  生产环境建议使用 DTO
        return userRepository.findAll();
    }

    /**
     * 20251001  获取指定用户的月度考勤记录
     * 
     * @param userId 20251001  用户ID
     * @param year   20251001  年份
     * @param month  20251001  月份
     * @return       20251001  每日考勤记录列表
     */
    @GetMapping("/users/{userId}/attendance")
    public List<DailyAttendance> getUserAttendance(
            @PathVariable Long userId,
            @RequestParam int year,
            @RequestParam int month) {
        
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate start = yearMonth.atDay(1);
        LocalDate end = yearMonth.atEndOfMonth();
        
        return dailyAttendanceRepository.findByUserIdAndDateBetween(userId, start, end);
    }

    /**
     * 20251001  获取指定用户的请假记录
     * 
     * @param userId 20251001  用户ID
     * @return       20251001  请假申请列表
     */
    @GetMapping("/users/{userId}/leaves")
    public List<LeaveApplication> getUserLeaves(@PathVariable Long userId) {
        return leaveApplicationRepository.findByUserIdOrderByDateDesc(userId);
    }

    /**
     * 20251001  获取所有待审批的请假申请
     * 
     * @return 20251001  待审批申请列表
     */
    @GetMapping("/leaves/pending")
    public List<LeaveApplication> getPendingLeaves() {
        return leaveApplicationRepository.findByStatusOrderByCreatedAtDesc("PENDING");
    }

    /**
     * 20251001  获取已取消的请假申请（通知）
     * 
     * @return 20251001  已取消申请列表
     */
    @GetMapping("/leaves/cancelled")
    public List<LeaveApplication> getCancelledLeaves() {
        return leaveApplicationRepository.findByStatusOrderByCreatedAtDesc("CANCELLED");
    }

    /**
     * 20251001  确认已取消的申请（标记为已读/删除）
     * 20251001  这里我们选择删除记录，或者可以增加一个 isRead 字段。为了简单，我们使用 DELETE 逻辑。
     * 
     * @param id 20251001  申请ID
     * @return   20251001  操作结果
     */
    @DeleteMapping("/leaves/{id}")
    public ResponseEntity<Map<String, Object>> deleteLeaveApplication(@PathVariable Long id) {
        leaveApplicationRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("success", true));
    }

    /**
     * 20251001  删除所有请假记录
     * 
     * @return 20251001  操作结果
     */
    @DeleteMapping("/leaves/all")
    public ResponseEntity<Map<String, Object>> deleteAllLeaves() {
        leaveApplicationRepository.deleteAll();
        return ResponseEntity.ok(Map.of("success", true, "message", "所有请假记录已删除"));
    }

    /**
     * 20251001  审批请假申请
     * 
     * @param id 20251001  申请ID
     * @return   20251001  审批结果
     */
    @PostMapping("/leaves/{id}/approve")
    public ResponseEntity<Map<String, Object>> approveLeave(@PathVariable Long id) {
        return processLeave(id, "APPROVED");
    }

    /**
     * 20251001  拒绝请假申请
     * 
     * @param id 20251001  申请ID
     * @return   20251001  拒绝结果
     */
    @PostMapping("/leaves/{id}/reject")
    public ResponseEntity<Map<String, Object>> rejectLeave(@PathVariable Long id) {
        return processLeave(id, "REJECTED");
    }

    private ResponseEntity<Map<String, Object>> processLeave(Long id, String status) {
        Optional<LeaveApplication> appOpt = leaveApplicationRepository.findById(id);
        if (appOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "申请不存在"));
        }

        LeaveApplication app = appOpt.get();
        app.setStatus(status);
        app.setReviewedAt(java.time.LocalDateTime.now());
        leaveApplicationRepository.save(app);

        // 20251001  如果是批准，需要同步更新 DailyAttendance 表
        if ("APPROVED".equals(status)) {
            User user = app.getUser();
            LocalDate date = app.getDate();

            DailyAttendance daily = dailyAttendanceRepository.findByUserAndDate(user, date)
                    .orElseGet(() -> {
                        DailyAttendance da = new DailyAttendance();
                        da.setUser(user);
                        da.setDate(date);
                        return da;
                    });

            daily.setStatus("Leave");
            daily.setCorrectionReason("请假: " + app.getType() + (app.getReason() != null ? " - " + app.getReason() : ""));
            daily.setIsModified(true);
            dailyAttendanceRepository.save(daily);
        }

        return ResponseEntity.ok(Map.of("success", true, "message", "操作成功"));
    }

    /**
     * 20251101  获取待审批的补卡申请
     */
    @GetMapping("/corrections/pending")
    public List<AttendanceCorrection> getPendingCorrections() {
        return correctionRepository.findByStatus("PENDING");
    }

    /**
     * 20251101  审批补卡申请
     */
    @PostMapping("/corrections/{id}/approve")
    public ResponseEntity<Map<String, Object>> approveCorrection(@PathVariable Long id) {
        return processCorrection(id, "APPROVED");
    }

    /**
     * 20251101  拒绝补卡申请
     */
    @PostMapping("/corrections/{id}/reject")
    public ResponseEntity<Map<String, Object>> rejectCorrection(@PathVariable Long id) {
        return processCorrection(id, "REJECTED");
    }

    private ResponseEntity<Map<String, Object>> processCorrection(Long id, String status) {
        Optional<AttendanceCorrection> opt = correctionRepository.findById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "申请不存在"));
        }

        AttendanceCorrection correction = opt.get();
        correction.setStatus(status);
        correction.setReviewedAt(java.time.Instant.now());
        correctionRepository.save(correction);

        if ("APPROVED".equals(status)) {
            DailyAttendance daily = correction.getDailyAttendance();
            daily.setCheckIn(correction.getNewCheckIn());
            daily.setCheckOut(correction.getNewCheckOut());
            daily.setIsModified(true);
            daily.setCorrectionReason(correction.getReason());

            // Recalculate status
            User user = daily.getUser();
            LocalDate date = daily.getDate();
            String newStatus = statusService.calculateStatus(user, date, daily.getCheckIn(), daily.getCheckOut());
            daily.setStatus("Corrected" + newStatus);

            // Recalculate work time (Need to access logic in ClockController or move it to Service)
            // For now, we assume we can call a public method on ClockController or duplicate logic.
            // Best practice: Move computeWorkedMinutes to StatusCalculationService.
            // As a quick fix, let's inject ClockController and make the method public there? 
            // Or just duplicate simple logic if it's simple. 
            // Let's use the injected ClockController if we made the method public.
            // Wait, computeWorkedMinutes is private in ClockController.
            // I will use reflection or better, move logic to service in next refactor.
            // For now, let's copy the logic or assuming statusService can do it.
            // Actually, let's just make it public in ClockController in a separate step or duplicate here for safety.
            
            // Duplicate logic from ClockController for safety now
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
     * 20251001  重置用户密码
     * 
     * @param id   20251001  用户ID
     * @param body 20251001  包含新密码的请求体
     * @return     20251001  重置结果
     */
    @PostMapping("/users/{id}/reset-password")
    public ResponseEntity<Map<String, Object>> resetPassword(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String newPassword = body.get("password");
        if (newPassword == null || newPassword.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "密码不能为空"));
        }
        if (newPassword.length() < 8) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "密码长度不能少于8位"));
        }

        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "用户不存在"));
        }

        User user = userOpt.get();
        user.setPassword(newPassword);
        userRepository.save(user);

        // 20251001  创建系统通知
        SystemNotification notification = new SystemNotification(
            user,
            "您的账号密码已被管理员重置，请尽快修改。",
            "PASSWORD_RESET"
        );
        systemNotificationRepository.save(notification);

        return ResponseEntity.ok(Map.of("success", true, "message", "密码重置成功"));
    }
}
