package com.liuyuxi.attendance.clock;

import com.liuyuxi.attendance.record.*;
import com.liuyuxi.attendance.service.StatusCalculationService;
import com.liuyuxi.attendance.user.User;
import com.liuyuxi.attendance.user.UserRepository;
import com.liuyuxi.attendance.notification.SystemNotification;
import com.liuyuxi.attendance.notification.SystemNotificationRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 20251101  考勤控制器
 * 20251101  处理打卡、补卡、请假及考勤统计
 */
@RestController
@RequestMapping("/api/clock")
@CrossOrigin(origins = "http://localhost:5173")
public class ClockController {

    private final UserRepository userRepository;
    private final AttendanceRecordRepository recordRepository;
    private final DailyAttendanceRepository dailyRepository;
    private final AttendanceCorrectionRepository correctionRepository;
    private final StatusCalculationService statusService;
    private final LeaveApplicationRepository leaveApplicationRepository;
    private final SystemNotificationRepository systemNotificationRepository;
    // 20251101  直接使用服务器系统默认时区（日本时间）
    private final ZoneId zone = ZoneId.systemDefault();

    public ClockController(UserRepository userRepository, 
                           AttendanceRecordRepository recordRepository,
                           DailyAttendanceRepository dailyRepository,
                           AttendanceCorrectionRepository correctionRepository,
                           StatusCalculationService statusService,
                           LeaveApplicationRepository leaveApplicationRepository,
                           SystemNotificationRepository systemNotificationRepository) {
        this.userRepository = userRepository;
        this.recordRepository = recordRepository;
        this.dailyRepository = dailyRepository;
        this.correctionRepository = correctionRepository;
        this.statusService = statusService;
        this.leaveApplicationRepository = leaveApplicationRepository;
        this.systemNotificationRepository = systemNotificationRepository;
    }

    /**
     * 20251101  上班打卡
     * 
     * @param userId 20251101  用户ID
     * @return       20251101  打卡结果
     */
    @PostMapping("/in")
    public ResponseEntity<Map<String, Object>> clockIn(@RequestHeader("X-User-Id") Long userId) {
        return performPunch(userId, PunchType.IN);
    }

    /**
     * 20251101  下班打卡
     * 
     * @param userId 20251101  用户ID
     * @return       20251101  打卡结果
     */
    @PostMapping("/out")
    public ResponseEntity<Map<String, Object>> clockOut(@RequestHeader("X-User-Id") Long userId) {
        return performPunch(userId, PunchType.OUT);
    }

    /**
     * 20251101  补卡申请
     * 20251101  修正指定日期的上下班时间
     * 
     * @param userId  20251101  用户ID
     * @param payload 20251101  补卡信息
     * @return        20251101  申请结果
     */
    @PostMapping("/correct")
    public ResponseEntity<Map<String, Object>> correct(
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody Map<String, Object> payload) {
        String dateStr = (String) payload.get("date");
        String newCheckInStr = (String) payload.get("newCheckIn");
        String newCheckOutStr = (String) payload.get("newCheckOut");
        String reason = (String) payload.get("reason");

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        LocalDate date = LocalDate.parse(dateStr);
        
        // 20251101  获取或创建当日考勤记录
        DailyAttendance daily = dailyRepository.findByUserAndDate(user, date)
                .orElseGet(() -> {
                    DailyAttendance da = new DailyAttendance();
                    da.setUser(user);
                    da.setDate(date);
                    return da;
                });

        if (daily.getId() == null) {
            dailyRepository.save(daily);
        }

        // 20251101  创建补卡记录
        AttendanceCorrection correction = new AttendanceCorrection();
        correction.setDailyAttendance(daily);
        correction.setOriginalCheckIn(daily.getCheckIn());
        correction.setOriginalCheckOut(daily.getCheckOut());
        correction.setReason(reason);
        correction.setOperatorId(userId);

        // 20251101  解析新时间
        Instant newCheckIn = null;
        if (newCheckInStr != null && !newCheckInStr.isEmpty()) {
            LocalTime t = LocalTime.parse(newCheckInStr);
            newCheckIn = date.atTime(t).atZone(zone).toInstant();
        }

        Instant newCheckOut = null;
        if (newCheckOutStr != null && !newCheckOutStr.isEmpty()) {
            LocalTime t = LocalTime.parse(newCheckOutStr);
            newCheckOut = date.atTime(t).atZone(zone).toInstant();
        }

        correction.setNewCheckIn(newCheckIn);
        correction.setNewCheckOut(newCheckOut);
        correctionRepository.save(correction);

        // 20251101  更新当日考勤
        daily.setCheckIn(newCheckIn);
        daily.setCheckOut(newCheckOut);
        daily.setIsModified(true); // 20251101  标记为已修改
        daily.setCorrectionReason(reason);

        // 20251101  重新计算状态 (如: 正常, 迟到, 早退)
        String status = statusService.calculateStatus(user, date, newCheckIn, newCheckOut);
        
        // 20251101  状态加上"Corrected"前缀，便于前端区分
        daily.setStatus("Corrected" + status);

        // 20251101  重新计算工时
        if (newCheckIn != null && newCheckOut != null) {
            int mins = computeWorkedMinutes(user, date, newCheckIn, newCheckOut);
            daily.setWorkTimeMinutes(mins);
        } else {
            daily.setWorkTimeMinutes(0);
        }

        dailyRepository.save(daily);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("daily", daily);
        return ResponseEntity.ok(response);
    }

    /**
     * 20251101  获取当前用户的所有请假申请（包括待审批和已审批）
     * 
     * @param userId 20251101  用户ID
     * @return       20251101  申请列表
     */
    @GetMapping("/leaves/my")
    public ResponseEntity<List<LeaveApplication>> getMyLeaves(@RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(leaveApplicationRepository.findByUserIdOrderByDateDesc(userId));
    }

    /**
     * 20251101  获取用户已批准的请假申请（用于通知）
     * 20251101  返回最近5条
     * 
     * @param userId 20251101  用户ID
     * @return       20251101  已批准申请列表
     */
    @GetMapping("/leaves/approved")
    public ResponseEntity<List<LeaveApplication>> getApprovedLeaves(@RequestHeader("X-User-Id") Long userId) {
        List<LeaveApplication> approved = leaveApplicationRepository.findByUserIdAndStatusOrderByDateDesc(userId, "APPROVED");
        if (approved.size() > 5) approved = approved.subList(0, 5);
        return ResponseEntity.ok(approved);
    }

    /**
     * 20251101  获取用户被拒绝的请假申请（用于通知）
     * 20251101  返回最近5条
     * 
     * @param userId 20251101  用户ID
     * @return       20251101  被拒绝申请列表
     */
    @GetMapping("/leaves/rejected")
    public ResponseEntity<List<LeaveApplication>> getRejectedLeaves(@RequestHeader("X-User-Id") Long userId) {
        List<LeaveApplication> rejected = leaveApplicationRepository.findByUserIdAndStatusOrderByDateDesc(userId, "REJECTED");
        if (rejected.size() > 5) rejected = rejected.subList(0, 5);
        return ResponseEntity.ok(rejected);
    }

    /**
     * 20251101  获取未读的系统通知（如密码重置）
     * 
     * @param userId 20251101  用户ID
     * @return       20251101  未读通知列表
     */
    @GetMapping("/notifications")
    public ResponseEntity<List<SystemNotification>> getSystemNotifications(@RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(systemNotificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId));
    }

    /**
     * 20251101  标记通知为已读
     * 
     * @param id 20251101  通知ID
     * @return   20251101  操作结果
     */
    @PostMapping("/notifications/{id}/read")
    public ResponseEntity<Map<String, Object>> markNotificationAsRead(@PathVariable Long id) {
        systemNotificationRepository.findById(id).ifPresent(notification -> {
            notification.setRead(true);
            systemNotificationRepository.save(notification);
        });
        return ResponseEntity.ok(Map.of("success", true));
    }

    /**
     * 20251101  申请请假
     * 20251101  批量处理多天请假 -> 改为提交到 LeaveApplication 等待审批
     * 
     * @param userId  20251101  用户ID
     * @param payload 20251101  请假信息
     * @return        20251101  申请结果
     */
    @PostMapping("/leave")
    public ResponseEntity<Map<String, Object>> leave(
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody Map<String, Object> payload) {
        
        try {
            List<String> dates = (List<String>) payload.get("dates");
            String type = (String) payload.get("type"); // 20251101  请假类型
            String reason = (String) payload.get("reason");
            
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            List<LeaveApplication> savedApplications = new ArrayList<>();

            for (String dateStr : dates) {
                LocalDate date = LocalDate.parse(dateStr);
                
                // 20251101  创建请假申请
                LeaveApplication application = new LeaveApplication();
                application.setUser(user);
                application.setDate(date);
                application.setType(type);
                application.setReason(reason);
                application.setStatus("PENDING");
                
                leaveApplicationRepository.save(application);
                savedApplications.add(application);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", savedApplications.size());
            response.put("message", "请假申请已提交，等待管理员审批");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 20251101  取消请假
     * 
     * @param userId  20251101  用户ID
     * @param payload 20251101  取消信息
     * @return        20251101  取消结果
     */
    @PostMapping("/leave/cancel")
    public ResponseEntity<Map<String, Object>> cancelLeave(
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody Map<String, Object> payload) {
        
        try {
            String dateStr = (String) payload.get("date");
            LocalDate date = LocalDate.parse(dateStr);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            // 20251101  1. 查找并更新 LeaveApplication 状态为 CANCELLED
            List<LeaveApplication> apps = leaveApplicationRepository.findByUserIdAndDate(userId, date);
            for (LeaveApplication app : apps) {
                // 20251101  如果是待审批或已批准的，标记为取消
                if ("PENDING".equals(app.getStatus()) || "APPROVED".equals(app.getStatus())) {
                    app.setStatus("CANCELLED");
                    leaveApplicationRepository.save(app);
                }
            }

            // 20251101  2. 如果考勤表中已经是 Leave 状态，恢复为正常/缺勤状态
            Optional<DailyAttendance> daOpt = dailyRepository.findByUserAndDate(user, date);
            if (daOpt.isPresent()) {
                DailyAttendance da = daOpt.get();
                // 20251101  只有状态为请假时才取消
                if ("Leave".equals(da.getStatus())) {
                    // 20251101  重新计算原来的状态
                    String status = statusService.calculateStatus(user, date, da.getCheckIn(), da.getCheckOut());
                    da.setStatus(status);
                    da.setCorrectionReason(null);
                    
                    // 20251101  如果没有打卡记录，重置修改标记
                    if (da.getCheckIn() == null && da.getCheckOut() == null) {
                        da.setIsModified(false);
                    }
                    dailyRepository.save(da);
                }
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 20251101  获取首页数据
     * 20251101  包括今日打卡、最近历史、连续出勤天数、本周状态等
     * 
     * @param userId 20251101  用户ID
     * @return       20251101  首页概览数据
     */
    @GetMapping("/home")
    public ResponseEntity<Map<String, Object>> getHomeSummary(@RequestHeader("X-User-Id") Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在: " + userId));

        LocalDate today = LocalDate.now(zone);

        // 20251101  1. 今日数据
        Map<String, Object> todaySummary = buildTodaySummary(user, today);
        
        // 20251101  2. 历史记录 (最近5天)
        List<Map<String, Object>> history = buildRecentHistory(user, today, 5);
        
        // 20251101  3. 连续出勤天数
        int workStreakDays = calculateWorkStreak(user, today);
        
        // 20251101  4. 周视图状态
        List<Map<String, Object>> weeklyStatus = buildWeeklyStatus(user, today);

        // 20251101  5. 月度概览
        Map<String, Object> monthlyOverview = calculateMonthlyOverview(user, today);

        Map<String, Object> response = new HashMap<>();
        response.put("today", todaySummary);
        response.put("history", history);
        response.put("workStreakDays", workStreakDays);
        response.put("weeklyStatus", weeklyStatus);
        response.put("monthlyOverview", monthlyOverview);

        return ResponseEntity.ok(response);
    }

    /**
     * 20251101  获取月度考勤历史
     * 20251101  返回指定月份每天的考勤详情
     * 
     * @param userId 20251101  用户ID
     * @param month  20251101  月份 (yyyy-MM)
     * @return       20251101  月度记录列表
     */
    @GetMapping("/history")
    public ResponseEntity<List<Map<String, Object>>> getMonthlyHistory(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(required = false) String month) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在: " + userId));

        YearMonth yearMonth;
        try {
            if (month == null || month.isEmpty()) {
                yearMonth = YearMonth.now(zone);
            } else {
                yearMonth = YearMonth.parse(month);
            }
        } catch (Exception e) {
            throw new RuntimeException("日期格式错误，应为 yyyy-MM");
        }

        LocalDate startOfMonth = yearMonth.atDay(1);
        LocalDate endOfMonth = yearMonth.atEndOfMonth();

        // 20251101  查询当月所有记录
        List<DailyAttendance> daList = dailyRepository.findByUserIdAndDateBetween(userId, startOfMonth, endOfMonth);
        Map<LocalDate, DailyAttendance> daMap = daList.stream()
                .collect(Collectors.toMap(DailyAttendance::getDate, da -> da));

        List<Map<String, Object>> historyList = new ArrayList<>();
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        // 20251101  遍历每一天，填补缺失记录
        for (LocalDate date = startOfMonth; !date.isAfter(endOfMonth); date = date.plusDays(1)) {
            DailyAttendance da = daMap.get(date);
            
            Map<String, Object> item = new HashMap<>();
            item.put("id", date.format(dateFormatter));
            item.put("date", date.format(dateFormatter));
            
            if (da != null) {
                // 20251101  后端格式化时间，避免前端时区差异导致显示错误
                item.put("checkIn", da.getCheckIn() != null ? da.getCheckIn().atZone(zone).format(timeFormatter) : null);
                item.put("checkOut", da.getCheckOut() != null ? da.getCheckOut().atZone(zone).format(timeFormatter) : null);
                
                // 20251101  如果是今天，实时计算状态，避免读取到旧的"Missing"状态
                if (date.equals(LocalDate.now(zone))) {
                    // 20251101  传入原始Instant进行计算，StatusCalculationService内部会处理
                    item.put("status", statusService.calculateStatus(user, date, da.getCheckIn(), da.getCheckOut()));
                } else {
                    item.put("status", da.getStatus());
                }

                item.put("isModified", da.getIsModified());
                item.put("correctionReason", da.getCorrectionReason());
                item.put("workTimeMinutes", da.getWorkTimeMinutes());
            } else {
                // 20251101  无记录时，计算应有状态（如缺卡或休息）
                String status = statusService.calculateStatus(user, date, null, null);
                item.put("checkIn", null);
                item.put("checkOut", null);
                item.put("status", status);
                item.put("isModified", false);
                item.put("correctionReason", null);
                item.put("workTimeMinutes", 0);
            }
            item.put("remark", "");

            historyList.add(item);
        }

        return ResponseEntity.ok(historyList);
    }

    /**
     * 20251101  执行打卡逻辑
     * 20251101  记录原始打卡数据并更新当日考勤
     * 
     * @param userId 20251101  用户ID
     * @param type   20251101  打卡类型
     * @return       20251101  操作结果
     */
    private ResponseEntity<Map<String, Object>> performPunch(Long userId, PunchType type) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在: " + userId));

        // 20251101  1. 保存原始打卡记录
        AttendanceRecord record = new AttendanceRecord(user, type);
        recordRepository.save(record);
        
        // 20251101  2. 获取或创建当日考勤
        LocalDate today = LocalDate.now(zone);
        DailyAttendance daily = dailyRepository.findByUserAndDate(user, today)
                .orElseGet(() -> {
                    DailyAttendance da = new DailyAttendance();
                    da.setUser(user);
                    da.setDate(today);
                    return da;
                });

        if (type == PunchType.IN) {
            // 20251101  上班打卡：只记录最早的一次
            if (daily.getCheckIn() == null) {
                daily.setCheckIn(record.getTimestamp());
            }
        } else {
            // 20251101  下班打卡：总是更新为最新一次
            // 20251101  如果已有下班记录，再次打卡标记为已修正
            // 20251101  防抖处理：只有当两次打卡间隔超过1分钟时才标记为修正
            if (daily.getCheckOut() != null) {
                long diffSeconds = Math.abs(ChronoUnit.SECONDS.between(daily.getCheckOut(), record.getTimestamp()));
                if (diffSeconds > 60) {
                    daily.setIsModified(true);
                }
            }
            daily.setCheckOut(record.getTimestamp());
        }

        // 20251101  3. 重新计算状态
        String status = statusService.calculateStatus(user, today, daily.getCheckIn(), daily.getCheckOut());
        daily.setStatus(status);

        // 20251101  4. 计算工时
        if (daily.getCheckIn() != null && daily.getCheckOut() != null) {
             int mins = computeWorkedMinutes(user, today, daily.getCheckIn(), daily.getCheckOut());
             daily.setWorkTimeMinutes(mins);
        }

        dailyRepository.save(daily);

        Map<String, Object> response = new HashMap<>();
        response.put("userId", userId);
        response.put("type", type.name());
        response.put("timestamp", record.getTimestamp());
        response.put("message", "打卡成功");

        return ResponseEntity.ok(response);
    }

    // --- 辅助方法 ---

    // 20251101  构建今日概览
    private Map<String, Object> buildTodaySummary(User user, LocalDate day) {
        Optional<DailyAttendance> daOpt = dailyRepository.findByUserAndDate(user, day);
        
        Instant firstIn = null;
        Instant lastOut = null;
        long workedMinutes = 0;
        boolean isModified = false;

        if (daOpt.isPresent()) {
            DailyAttendance da = daOpt.get();
            firstIn = da.getCheckIn();
            lastOut = da.getCheckOut();
            workedMinutes = da.getWorkTimeMinutes() != null ? da.getWorkTimeMinutes() : 0;
            isModified = Boolean.TRUE.equals(da.getIsModified());
        }

        Map<String, Object> todaySummary = new HashMap<>();
        // 20251101  后端格式化时间，避免前端时区问题
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
        todaySummary.put("firstIn", firstIn != null ? firstIn.atZone(zone).format(fmt) : null);
        todaySummary.put("lastOut", lastOut != null ? lastOut.atZone(zone).format(fmt) : null);
        todaySummary.put("workedMinutes", workedMinutes);
        todaySummary.put("isModified", isModified);

        return todaySummary;
    }

    // 20251101  构建最近历史记录
    private List<Map<String, Object>> buildRecentHistory(User user, LocalDate today, int days) {
        List<Map<String, Object>> history = new ArrayList<>();
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        
        LocalDate startDay = today.minusDays(days);
        // 20251101  查询最近几天的记录
        List<DailyAttendance> das = dailyRepository.findByUserIdAndDateBetween(user.getId(), startDay, today.minusDays(1));
        
        Map<LocalDate, DailyAttendance> daMap = das.stream().collect(Collectors.toMap(DailyAttendance::getDate, d -> d));

        // 20251101  倒序遍历（从昨天往前）
        for (int i = 1; i <= days; i++) {
            LocalDate day = today.minusDays(i);
            DailyAttendance da = daMap.get(day);
            
            if (da != null) {
                Map<String, Object> item = new HashMap<>();
                item.put("date", day.toString());
                
                Instant in = da.getCheckIn();
                Instant out = da.getCheckOut();
                
                item.put("firstIn", in);
                item.put("lastOut", out);
                item.put("checkIn", in != null ? in.atZone(zone).format(timeFormatter) : null);
                item.put("checkOut", out != null ? out.atZone(zone).format(timeFormatter) : null);
                
                String status = da.getStatus();
                item.put("status", status);
                
                // 20251101  转换状态给前端显示
                item.put("checkInStatus", status.contains("Late") ? "late" : "normal");
                item.put("checkOutStatus", status.contains("Early") ? "early" : (status.contains("Overtime") ? "overtime" : "normal"));

                history.add(item);
            }
        }
        return history;
    }

    // 20251101  计算连续出勤天数
    private int calculateWorkStreak(User user, LocalDate today) {
        int streak = 0;
        LocalDate cursor = today;
        
        while (true) {
             // 20251101  简化处理节假日：如果是周末则直接跳过，不算中断也不算增加
             // 20251101  TODO: 实际应查询 Holiday 表
             if (cursor.getDayOfWeek().getValue() > 5) {
                 cursor = cursor.minusDays(1);
                 continue;
             }

             Optional<DailyAttendance> da = dailyRepository.findByUserAndDate(user, cursor);
             // 20251101  有打卡记录才算连续
             boolean present = da.isPresent() && da.get().getCheckIn() != null;
             
             // 20251101  如果请假（且没打卡），也视为中断（"不饶过请假休息"）
             // 20251101  如果是今天且还没打卡，不中断连续计算，继续往前看
             if (!present) {
                 if (cursor.equals(today)) {
                     cursor = cursor.minusDays(1);
                     continue;
                 }
                 break;
             }
             streak++;
             cursor = cursor.minusDays(1);
        }
        return streak;
    }

    // 20251101  构建周视图状态
    private List<Map<String, Object>> buildWeeklyStatus(User user, LocalDate today) {
        List<Map<String, Object>> weekly = new ArrayList<>();
        int dayOfWeek = today.getDayOfWeek().getValue(); 
        LocalDate monday = today.minusDays(dayOfWeek - 1);
        LocalDate sunday = monday.plusDays(6);
        
        List<DailyAttendance> das = dailyRepository.findByUserIdAndDateBetween(user.getId(), monday, sunday);
        Map<LocalDate, DailyAttendance> daMap = das.stream().collect(Collectors.toMap(DailyAttendance::getDate, d -> d));

        for (int i = 0; i < 7; i++) {
            LocalDate day = monday.plusDays(i);
            DailyAttendance da = daMap.get(day);
            
            String status;
            if (day.isAfter(today)) {
                status = "future";
            } else {
                 if (da != null && da.getStatus() != null) {
                     status = da.getStatus();
                 } else {
                     // 20251101  如果没有记录，计算状态（可能是 Absent, Missing, Holiday 等）
                     status = statusService.calculateStatus(user, day, null, null);
                 }
                 
                 // 20251101  处理 Corrected 前缀，确保前端能正确映射颜色
                 if (status.startsWith("Corrected")) {
                     status = status.substring(9);
                 }
                 status = status.toLowerCase();
            }

            Map<String, Object> item = new HashMap<>();
            item.put("date", day.toString());
            item.put("dayOfWeek", day.getDayOfWeek().getValue());
            item.put("status", status);
            weekly.add(item);
        }
        return weekly;
    }

    // 20251101  计算月度概览（工时等）
    private Map<String, Object> calculateMonthlyOverview(User user, LocalDate today) {
        YearMonth currentMonth = YearMonth.from(today);
        LocalDate startOfMonth = currentMonth.atDay(1);
        
        // 20251101  获取本月截止到今天的所有记录
        List<DailyAttendance> records = dailyRepository.findByUserIdAndDateBetween(user.getId(), startOfMonth, today);
        Map<LocalDate, DailyAttendance> recordMap = records.stream()
            .collect(Collectors.toMap(DailyAttendance::getDate, d -> d));
        
        long totalMinutes = records.stream()
                .mapToLong(r -> r.getWorkTimeMinutes() != null ? r.getWorkTimeMinutes() : 0)
                .sum();
                
        // 20251101  计算出勤率
        // 20251101  1. 确定本月截止到今天（含）应该出勤的天数（排除周末）
        // 20251101  这里简化处理：周一到周五为工作日
        int expectedWorkDays = 0;
        int actualWorkDays = 0;
        
        for (LocalDate date = startOfMonth; !date.isAfter(today); date = date.plusDays(1)) {
            // 20251101  简单排除周末，实际应结合节假日配置
            if (date.getDayOfWeek().getValue() <= 5) {
                expectedWorkDays++;
                
                DailyAttendance da = recordMap.get(date);
                // 20251101  有打卡记录（CheckIn不为空）或者状态为Leave/Holiday/Remote等视为正常出勤（这里简化为只要有记录且CheckIn不为空，或者状态是特殊类型）
                // 20251101  严格来说，缺勤是 Absent。
                // 20251101  如果数据库里没有记录，StatusService会计算为Absent。
                // 20251101  如果有记录，检查状态。
                
                boolean isPresent = false;
                if (da != null) {
                    if (da.getCheckIn() != null) {
                        isPresent = true;
                    } else if (da.getStatus() != null && (da.getStatus().contains("Leave") || da.getStatus().contains("Holiday"))) {
                        // 20251101  请假或节假日不算缺勤，视为达标（或者应该从分母排除？这里按用户要求"往下减"理解为 100% - 缺勤率）
                        // 20251101  用户说：从百分百往下减。意思是 缺勤一天就减一点。
                        // 20251101  那就是：出勤率 = (应出勤 - 缺勤) / 应出勤
                        isPresent = true; 
                    }
                }
                
                if (isPresent) {
                    actualWorkDays++;
                }
            }
        }
        
        double attendanceRate = expectedWorkDays == 0 ? 1.0 : (double) actualWorkDays / expectedWorkDays;
        
        Map<String, Object> map = new HashMap<>();
        map.put("attendanceRate", attendanceRate);
        map.put("punctualityRate", 0.0);
        map.put("totalWorkedMinutes", totalMinutes);
        return map;
    }

    private int computeWorkedMinutes(User user, LocalDate date, Instant checkIn, Instant checkOut) {
        if (checkIn == null || checkOut == null) return 0;
        long total = ChronoUnit.MINUTES.between(checkIn, checkOut);
        
        if (user.getRestStartTime() != null && user.getRestEndTime() != null) {
            // 20251101  将休息时间转为当天的 Instant
            Instant restStart = date.atTime(user.getRestStartTime()).atZone(zone).toInstant();
            Instant restEnd = date.atTime(user.getRestEndTime()).atZone(zone).toInstant();
            
            // 20251101  计算 [CheckIn, CheckOut] 与 [RestStart, RestEnd] 的交集
            Instant overlapStart = checkIn.isAfter(restStart) ? checkIn : restStart;
            Instant overlapEnd = checkOut.isBefore(restEnd) ? checkOut : restEnd;
            
            // 20251101  只有当交集有效（开始时间早于结束时间）时才扣除
            // 20251101  场景1：早退（在休息开始前下班）-> overlapEnd (CheckOut) < overlapStart (RestStart) -> 不扣
            // 20251101  场景2：晚到（在休息结束后上班）-> overlapEnd (RestEnd) < overlapStart (CheckIn) -> 不扣
            if (overlapEnd.isAfter(overlapStart)) {
                long overlap = ChronoUnit.MINUTES.between(overlapStart, overlapEnd);
                total -= Math.max(0, overlap);
            }
        }
        return (int) Math.max(0, total);
    }
}
