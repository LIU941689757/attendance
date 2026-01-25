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
 * 考勤打卡控制器
 *
 * 核心业务控制器，处理员工日常考勤相关的所有操作。
 * 主要功能：
 * 1. 打卡管理：处理上班打卡 (Clock In) 和下班打卡 (Clock Out)。
 * 2. 异常处理：处理补卡申请，修正打卡时间。
 * 3. 请假管理：员工提交请假申请，查询请假记录。
 * 4. 数据展示：提供首页概览、月度考勤历史、连续出勤天数等统计数据。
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
    
    // 统一使用服务器默认时区（通常应配置为业务所在时区，如 Asia/Tokyo 或 Asia/Shanghai）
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
     * 上班打卡
     *
     * 记录员工开始工作的时间。
     *
     * @param userId 从请求头获取的用户ID
     * @return 打卡结果
     */
    @PostMapping("/in")
    public ResponseEntity<Map<String, Object>> clockIn(@RequestHeader("X-User-Id") Long userId) {
        return performPunch(userId, PunchType.IN);
    }

    /**
     * 下班打卡
     *
     * 记录员工结束工作的时间。
     *
     * @param userId 从请求头获取的用户ID
     * @return 打卡结果
     */
    @PostMapping("/out")
    public ResponseEntity<Map<String, Object>> clockOut(@RequestHeader("X-User-Id") Long userId) {
        return performPunch(userId, PunchType.OUT);
    }

    /**
     * 提交补卡申请
     *
     * 当员工忘记打卡或打卡时间有误时，可以申请修正某一天的考勤记录。
     * 此接口当前实现为直接修正（自动批准），实际场景中通常需要管理员审批。
     *
     * @param userId  用户ID
     * @param payload 包含日期、新打卡时间和原因的请求体
     * @return 操作结果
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
        
        // 1. 获取当天的考勤记录，如果不存在则创建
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

        // 2. 创建补卡申请记录 (此处用作审计日志)
        AttendanceCorrection correction = new AttendanceCorrection();
        correction.setDailyAttendance(daily);
        correction.setOriginalCheckIn(daily.getCheckIn());
        correction.setOriginalCheckOut(daily.getCheckOut());
        correction.setReason(reason);
        correction.setOperatorId(userId);

        // 3. 解析用户提交的新时间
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
        correction.setStatus("APPROVED"); // 当前逻辑：直接批准生效
        correction.setReviewedAt(Instant.now());
        correctionRepository.save(correction);

        // 4. 更新考勤主表数据
        daily.setCheckIn(newCheckIn);
        daily.setCheckOut(newCheckOut);
        daily.setIsModified(true); // 标记为已修正
        daily.setCorrectionReason(reason);
        
        // 5. 重新计算当天的考勤状态
        String status = statusService.calculateStatus(user, date, newCheckIn, newCheckOut);
        daily.setStatus("Corrected" + status);
        
        // 6. 重新计算工时
        if (newCheckIn != null && newCheckOut != null) {
            int mins = computeWorkedMinutes(user, date, newCheckIn, newCheckOut);
            daily.setWorkTimeMinutes(mins);
        } else {
            daily.setWorkTimeMinutes(0);
        }
        dailyRepository.save(daily);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "考勤记录已更新");
        return ResponseEntity.ok(response);
    }

    /**
     * 获取我的请假记录
     *
     * @param userId 用户ID
     * @return 所有的请假申请列表
     */
    @GetMapping("/leaves/my")
    public ResponseEntity<List<LeaveApplication>> getMyLeaves(@RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(leaveApplicationRepository.findByUserIdOrderByDateDesc(userId));
    }

    /**
     * 获取已批准的请假（用于通知）
     *
     * @param userId 用户ID
     * @return 最近5条已批准的申请
     */
    @GetMapping("/leaves/approved")
    public ResponseEntity<List<LeaveApplication>> getApprovedLeaves(@RequestHeader("X-User-Id") Long userId) {
        List<LeaveApplication> approved = leaveApplicationRepository.findByUserIdAndStatusOrderByDateDesc(userId, "APPROVED");
        if (approved.size() > 5) approved = approved.subList(0, 5);
        return ResponseEntity.ok(approved);
    }

    /**
     * 获取被拒绝的请假（用于通知）
     *
     * @param userId 用户ID
     * @return 最近5条被拒绝的申请
     */
    @GetMapping("/leaves/rejected")
    public ResponseEntity<List<LeaveApplication>> getRejectedLeaves(@RequestHeader("X-User-Id") Long userId) {
        List<LeaveApplication> rejected = leaveApplicationRepository.findByUserIdAndStatusOrderByDateDesc(userId, "REJECTED");
        if (rejected.size() > 5) rejected = rejected.subList(0, 5);
        return ResponseEntity.ok(rejected);
    }

    /**
     * 获取未读的系统通知
     *
     * 如密码重置通知、个人信息修改通知等。
     *
     * @param userId 用户ID
     * @return 未读通知列表
     */
    @GetMapping("/notifications")
    public ResponseEntity<List<SystemNotification>> getSystemNotifications(@RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(systemNotificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId));
    }

    /**
     * 标记通知为已读
     *
     * @param id 通知ID
     * @return 操作结果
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
     * 提交请假申请
     *
     * 支持一次性提交多天的请假申请。
     *
     * @param userId  用户ID
     * @param payload 包含日期列表、请假类型和原因
     * @return 申请结果
     */
    @PostMapping("/leave")
    public ResponseEntity<Map<String, Object>> leave(
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody Map<String, Object> payload) {
        
        try {
            List<String> dates = (List<String>) payload.get("dates");
            String type = (String) payload.get("type"); // 请假类型：如病假、事假
            String reason = (String) payload.get("reason");
            
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            List<LeaveApplication> savedApplications = new ArrayList<>();

            // 遍历每一天，生成单独的申请记录
            for (String dateStr : dates) {
                LocalDate date = LocalDate.parse(dateStr);
                
                LeaveApplication application = new LeaveApplication();
                application.setUser(user);
                application.setDate(date);
                application.setType(type);
                application.setReason(reason);
                application.setStatus("PENDING"); // 初始状态为待审批
                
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
     * 取消请假申请
     *
     * 用户撤销之前提交的请假申请。
     *
     * @param userId  用户ID
     * @param payload 包含要取消的日期
     * @return 操作结果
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
            
            // 1. 查找并取消 LeaveApplication (待审批或已批准的)
            List<LeaveApplication> apps = leaveApplicationRepository.findByUserIdAndDate(userId, date);
            for (LeaveApplication app : apps) {
                if ("PENDING".equals(app.getStatus()) || "APPROVED".equals(app.getStatus())) {
                    app.setStatus("CANCELLED");
                    leaveApplicationRepository.save(app);
                }
            }

            // 2. 如果考勤表中已经是 Leave 状态，需要恢复为正常逻辑计算的状态
            Optional<DailyAttendance> daOpt = dailyRepository.findByUserAndDate(user, date);
            if (daOpt.isPresent()) {
                DailyAttendance da = daOpt.get();
                if ("Leave".equals(da.getStatus())) {
                    // 重新根据打卡记录计算状态
                    String status = statusService.calculateStatus(user, date, da.getCheckIn(), da.getCheckOut());
                    da.setStatus(status);
                    da.setCorrectionReason(null);
                    
                    // 如果没有打卡记录，重置修改标记，视为无记录状态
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
     * 获取首页概览数据
     *
     * 聚合展示用户最关心的信息：今日打卡状态、最近历史、连胜天数、本周概览及月度统计。
     *
     * @param userId 用户ID
     * @return 首页数据 Map
     */
    @GetMapping("/home")
    public ResponseEntity<Map<String, Object>> getHomeSummary(@RequestHeader("X-User-Id") Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在: " + userId));

        LocalDate today = LocalDate.now(zone);

        // 1. 获取今日实时打卡数据
        Map<String, Object> todaySummary = buildTodaySummary(user, today);
        
        // 2. 获取最近5天的历史记录
        List<Map<String, Object>> history = buildRecentHistory(user, today, 5);
        
        // 3. 计算连续出勤天数
        int workStreakDays = calculateWorkStreak(user, today);
        
        // 4. 构建本周每天的状态视图
        List<Map<String, Object>> weeklyStatus = buildWeeklyStatus(user, today);

        // 5. 计算本月出勤率和总工时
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
     * 获取月度考勤历史
     *
     * 返回指定月份每一天的详细考勤记录，用于日历展示。
     *
     * @param userId 用户ID
     * @param month  月份字符串 (格式 yyyy-MM)
     * @return 每日记录列表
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

        // 查询数据库中该月已有的记录
        List<DailyAttendance> daList = dailyRepository.findByUserIdAndDateBetween(userId, startOfMonth, endOfMonth);
        Map<LocalDate, DailyAttendance> daMap = daList.stream()
                .collect(Collectors.toMap(DailyAttendance::getDate, da -> da));

        List<Map<String, Object>> historyList = new ArrayList<>();
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        // 遍历该月每一天，补全缺失的日期记录
        for (LocalDate date = startOfMonth; !date.isAfter(endOfMonth); date = date.plusDays(1)) {
            DailyAttendance da = daMap.get(date);
            
            Map<String, Object> item = new HashMap<>();
            item.put("id", date.format(dateFormatter));
            item.put("date", date.format(dateFormatter));
            
            if (da != null) {
                // 格式化时间
                item.put("checkIn", da.getCheckIn() != null ? da.getCheckIn().atZone(zone).format(timeFormatter) : null);
                item.put("checkOut", da.getCheckOut() != null ? da.getCheckOut().atZone(zone).format(timeFormatter) : null);
                
                // 如果是今天，实时计算状态以提供即时反馈
                if (date.equals(LocalDate.now(zone))) {
                    item.put("status", statusService.calculateStatus(user, date, da.getCheckIn(), da.getCheckOut()));
                } else {
                    item.put("status", da.getStatus());
                }

                item.put("isModified", da.getIsModified());
                item.put("correctionReason", da.getCorrectionReason());
                item.put("workTimeMinutes", da.getWorkTimeMinutes());
            } else {
                // 数据库无记录时，计算理论状态（如：缺勤、节假日）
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
     * 执行打卡逻辑
     *
     * 核心私有方法，处理打卡的实际存储和状态更新。
     *
     * @param userId 用户ID
     * @param type   打卡类型 (IN:上班, OUT:下班)
     * @return 操作结果
     */
    private ResponseEntity<Map<String, Object>> performPunch(Long userId, PunchType type) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在: " + userId));

        // 1. 保存原始打卡记录 (Punch Log)
        AttendanceRecord record = new AttendanceRecord(user, type);
        recordRepository.save(record);
        
        // 2. 获取或初始化当天的考勤汇总记录 (Daily Summary)
        LocalDate today = LocalDate.now(zone);
        DailyAttendance daily = dailyRepository.findByUserAndDate(user, today)
                .orElseGet(() -> {
                    DailyAttendance da = new DailyAttendance();
                    da.setUser(user);
                    da.setDate(today);
                    return da;
                });

        if (type == PunchType.IN) {
            // 上班打卡：只记录当天的第一次打卡
            if (daily.getCheckIn() == null) {
                daily.setCheckIn(record.getTimestamp());
            }
        } else {
            // 下班打卡：总是更新为最后一次打卡
            // 如果已经打过下班卡，且间隔超过1分钟，视为修正（防抖）
            if (daily.getCheckOut() != null) {
                long diffSeconds = Math.abs(ChronoUnit.SECONDS.between(daily.getCheckOut(), record.getTimestamp()));
                if (diffSeconds > 60) {
                    daily.setIsModified(true);
                }
            }
            daily.setCheckOut(record.getTimestamp());
        }

        // 3. 实时重新计算考勤状态
        String status = statusService.calculateStatus(user, today, daily.getCheckIn(), daily.getCheckOut());
        daily.setStatus(status);

        // 4. 计算当日工时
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

    // 构建今日数据概览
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
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
        todaySummary.put("firstIn", firstIn != null ? firstIn.atZone(zone).format(fmt) : null);
        todaySummary.put("lastOut", lastOut != null ? lastOut.atZone(zone).format(fmt) : null);
        todaySummary.put("workedMinutes", workedMinutes);
        todaySummary.put("isModified", isModified);

        return todaySummary;
    }

    // 构建最近历史记录
    private List<Map<String, Object>> buildRecentHistory(User user, LocalDate today, int days) {
        List<Map<String, Object>> history = new ArrayList<>();
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        
        LocalDate startDay = today.minusDays(days);
        List<DailyAttendance> das = dailyRepository.findByUserIdAndDateBetween(user.getId(), startDay, today.minusDays(1));
        
        Map<LocalDate, DailyAttendance> daMap = das.stream().collect(Collectors.toMap(DailyAttendance::getDate, d -> d));

        // 倒序遍历（从昨天往前）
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
                
                // 转换状态给前端显示 (CSS样式映射)
                item.put("checkInStatus", status.contains("Late") ? "late" : "normal");
                item.put("checkOutStatus", status.contains("Early") ? "early" : (status.contains("Overtime") ? "overtime" : "normal"));

                history.add(item);
            }
        }
        return history;
    }

    // 计算连续出勤天数 (Streak)
    private int calculateWorkStreak(User user, LocalDate today) {
        int streak = 0;
        LocalDate cursor = today;
        
        while (true) {
             // 简化处理：如果是周末则跳过，不算中断也不增加连胜
             if (cursor.getDayOfWeek().getValue() > 5) {
                 cursor = cursor.minusDays(1);
                 continue;
             }

             Optional<DailyAttendance> da = dailyRepository.findByUserAndDate(user, cursor);
             // 只有存在打卡记录才算连续
             boolean present = da.isPresent() && da.get().getCheckIn() != null;
             
             // 如果没打卡
             if (!present) {
                 // 如果是今天且还没打卡，不应该中断连胜计算（今天还没结束），继续往前看
                 if (cursor.equals(today)) {
                     cursor = cursor.minusDays(1);
                     continue;
                 }
                 // 否则中断
                 break;
             }
             streak++;
             cursor = cursor.minusDays(1);
        }
        return streak;
    }

    // 构建本周视图状态
    private List<Map<String, Object>> buildWeeklyStatus(User user, LocalDate today) {
        List<Map<String, Object>> weekly = new ArrayList<>();
        int dayOfWeek = today.getDayOfWeek().getValue(); 
        LocalDate monday = today.minusDays(dayOfWeek - 1); // 本周一
        LocalDate sunday = monday.plusDays(6); // 本周日
        
        List<DailyAttendance> das = dailyRepository.findByUserIdAndDateBetween(user.getId(), monday, sunday);
        Map<LocalDate, DailyAttendance> daMap = das.stream().collect(Collectors.toMap(DailyAttendance::getDate, d -> d));

        for (int i = 0; i < 7; i++) {
            LocalDate day = monday.plusDays(i);
            DailyAttendance da = daMap.get(day);
            
            String status;
            if (day.isAfter(today)) {
                status = "future"; // 未来日期
            } else {
                 if (da != null && da.getStatus() != null) {
                     status = da.getStatus();
                 } else {
                     // 无记录则计算理论状态
                     status = statusService.calculateStatus(user, day, null, null);
                 }
                 
                 // 去除 "Corrected" 前缀，确保前端能正确映射颜色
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

    // 计算月度概览（工时、出勤率）
    private Map<String, Object> calculateMonthlyOverview(User user, LocalDate today) {
        YearMonth currentMonth = YearMonth.from(today);
        LocalDate startOfMonth = currentMonth.atDay(1);
        
        // 获取本月截止到今天的所有记录
        List<DailyAttendance> records = dailyRepository.findByUserIdAndDateBetween(user.getId(), startOfMonth, today);
        Map<LocalDate, DailyAttendance> recordMap = records.stream()
            .collect(Collectors.toMap(DailyAttendance::getDate, d -> d));
        
        long totalMinutes = records.stream()
                .mapToLong(r -> r.getWorkTimeMinutes() != null ? r.getWorkTimeMinutes() : 0)
                .sum();
                
        // 计算出勤率逻辑：(应出勤天数 - 缺勤天数) / 应出勤天数
        int expectedWorkDays = 0;
        int actualWorkDays = 0;
        
        for (LocalDate date = startOfMonth; !date.isAfter(today); date = date.plusDays(1)) {
            // 简单排除周末，视为工作日
            if (date.getDayOfWeek().getValue() <= 5) {
                expectedWorkDays++;
                
                DailyAttendance da = recordMap.get(date);
                boolean isPresent = false;
                if (da != null) {
                    if (da.getCheckIn() != null) {
                        isPresent = true; // 有打卡记录
                    } else if (da.getStatus() != null && (da.getStatus().contains("Leave") || da.getStatus().contains("Holiday"))) {
                        isPresent = true; // 请假或节假日不算缺勤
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
        map.put("punctualityRate", 0.0); // 暂未实现准点率计算
        map.put("totalWorkedMinutes", totalMinutes);
        return map;
    }

    /**
     * 计算当日工时 (分钟)
     *
     * 自动扣除设定的午休时间。
     *
     * @param user     用户对象，包含休息时间配置
     * @param date     日期
     * @param checkIn  上班时间
     * @param checkOut 下班时间
     * @return 实际工作分钟数
     */
    public int computeWorkedMinutes(User user, LocalDate date, Instant checkIn, Instant checkOut) {
        if (checkIn == null || checkOut == null) return 0;
        
        // 总时长
        long total = ChronoUnit.MINUTES.between(checkIn, checkOut);
        
        // 扣除休息时间
        if (user.getRestStartTime() != null && user.getRestEndTime() != null) {
            // 将休息配置转换为当天的具体时间点
            Instant restStart = date.atTime(user.getRestStartTime()).atZone(zone).toInstant();
            Instant restEnd = date.atTime(user.getRestEndTime()).atZone(zone).toInstant();
            
            // 计算工作时间段与休息时间段的交集
            Instant overlapStart = checkIn.isAfter(restStart) ? checkIn : restStart;
            Instant overlapEnd = checkOut.isBefore(restEnd) ? checkOut : restEnd;
            
            // 如果存在交集，则扣除这部分时间
            if (overlapEnd.isAfter(overlapStart)) {
                long overlap = ChronoUnit.MINUTES.between(overlapStart, overlapEnd);
                total -= Math.max(0, overlap);
            }
        }
        return (int) Math.max(0, total);
    }
}
