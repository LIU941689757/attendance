package com.liuyuxi.attendance.clock;

import com.liuyuxi.attendance.record.*;
import com.liuyuxi.attendance.service.StatusCalculationService;
import com.liuyuxi.attendance.user.User;
import com.liuyuxi.attendance.user.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 考勤控制器
 * 处理打卡、补卡、请假及考勤统计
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
    private final ZoneId zone = ZoneId.of("Asia/Shanghai");

    public ClockController(UserRepository userRepository, 
                           AttendanceRecordRepository recordRepository,
                           DailyAttendanceRepository dailyRepository,
                           AttendanceCorrectionRepository correctionRepository,
                           StatusCalculationService statusService) {
        this.userRepository = userRepository;
        this.recordRepository = recordRepository;
        this.dailyRepository = dailyRepository;
        this.correctionRepository = correctionRepository;
        this.statusService = statusService;
    }

    /**
     * 上班打卡
     */
    @PostMapping("/in")
    public ResponseEntity<Map<String, Object>> clockIn(@RequestHeader("X-User-Id") Long userId) {
        return performPunch(userId, PunchType.IN);
    }

    /**
     * 下班打卡
     */
    @PostMapping("/out")
    public ResponseEntity<Map<String, Object>> clockOut(@RequestHeader("X-User-Id") Long userId) {
        return performPunch(userId, PunchType.OUT);
    }

    /**
     * 补卡申请
     * 修正指定日期的上下班时间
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
        
        // 获取或创建当日考勤记录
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

        // 创建补卡记录
        AttendanceCorrection correction = new AttendanceCorrection();
        correction.setDailyAttendance(daily);
        correction.setOriginalCheckIn(daily.getCheckIn());
        correction.setOriginalCheckOut(daily.getCheckOut());
        correction.setReason(reason);
        correction.setOperatorId(userId);

        // 解析新时间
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

        // 更新当日考勤
        daily.setCheckIn(newCheckIn);
        daily.setCheckOut(newCheckOut);
        daily.setIsModified(true); // 标记为已修改
        daily.setCorrectionReason(reason);

        // 重新计算状态 (如: 正常, 迟到, 早退)
        String status = statusService.calculateStatus(user, date, newCheckIn, newCheckOut);
        
        // 状态加上"Corrected"前缀，便于前端区分
        daily.setStatus("Corrected" + status);

        // 重新计算工时
        if (newCheckIn != null && newCheckOut != null) {
            daily.setWorkTimeMinutes((int) ChronoUnit.MINUTES.between(newCheckIn, newCheckOut));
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
     * 申请请假
     * 批量处理多天请假
     */
    @PostMapping("/leave")
    public ResponseEntity<Map<String, Object>> leave(
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody Map<String, Object> payload) {
        
        try {
            List<String> dates = (List<String>) payload.get("dates");
            String type = (String) payload.get("type"); // 请假类型
            String reason = (String) payload.get("reason");
            
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            List<DailyAttendance> savedRecords = new ArrayList<>();

            for (String dateStr : dates) {
                LocalDate date = LocalDate.parse(dateStr);
                
                DailyAttendance daily = dailyRepository.findByUserAndDate(user, date)
                        .orElseGet(() -> {
                            DailyAttendance da = new DailyAttendance();
                            da.setUser(user);
                            da.setDate(date);
                            return da;
                        });
                
                // 设置状态为请假
                daily.setStatus("Leave");
                daily.setCorrectionReason("请假: " + type + (reason != null && !reason.isEmpty() ? " - " + reason : ""));
                daily.setIsModified(true);
                
                dailyRepository.save(daily);
                savedRecords.add(daily);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", savedRecords.size());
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
     * 取消请假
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
            
            Optional<DailyAttendance> daOpt = dailyRepository.findByUserAndDate(user, date);
            if (daOpt.isPresent()) {
                DailyAttendance da = daOpt.get();
                // 只有状态为请假时才取消
                if ("Leave".equals(da.getStatus())) {
                    // 重新计算原来的状态
                    String status = statusService.calculateStatus(user, date, da.getCheckIn(), da.getCheckOut());
                    da.setStatus(status);
                    da.setCorrectionReason(null);
                    
                    // 如果没有打卡记录，重置修改标记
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
     * 获取首页数据
     * 包括今日打卡、最近历史、连续出勤天数、本周状态等
     */
    @GetMapping("/home")
    public ResponseEntity<Map<String, Object>> getHomeSummary(@RequestHeader("X-User-Id") Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在: " + userId));

        LocalDate today = LocalDate.now(zone);

        // 1. 今日数据
        Map<String, Object> todaySummary = buildTodaySummary(user, today);
        
        // 2. 历史记录 (最近5天)
        List<Map<String, Object>> history = buildRecentHistory(user, today, 5);
        
        // 3. 连续出勤天数
        int workStreakDays = calculateWorkStreak(user, today);
        
        // 4. 周视图状态
        List<Map<String, Object>> weeklyStatus = buildWeeklyStatus(user, today);

        // 5. 月度概览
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
     * 返回指定月份每天的考勤详情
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

        // 查询当月所有记录
        List<DailyAttendance> daList = dailyRepository.findByUserIdAndDateBetween(userId, startOfMonth, endOfMonth);
        Map<LocalDate, DailyAttendance> daMap = daList.stream()
                .collect(Collectors.toMap(DailyAttendance::getDate, da -> da));

        List<Map<String, Object>> historyList = new ArrayList<>();
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        // 遍历每一天，填补缺失记录
        for (LocalDate date = startOfMonth; !date.isAfter(endOfMonth); date = date.plusDays(1)) {
            DailyAttendance da = daMap.get(date);
            
            Map<String, Object> item = new HashMap<>();
            item.put("id", date.format(dateFormatter));
            item.put("date", date.format(dateFormatter));
            
            if (da != null) {
                item.put("checkIn", da.getCheckIn() != null ? da.getCheckIn().atZone(zone).format(timeFormatter) : null);
                item.put("checkOut", da.getCheckOut() != null ? da.getCheckOut().atZone(zone).format(timeFormatter) : null);
                item.put("status", da.getStatus());
                item.put("isModified", da.getIsModified());
                item.put("correctionReason", da.getCorrectionReason());
                item.put("workTimeMinutes", da.getWorkTimeMinutes());
            } else {
                // 无记录时，计算应有状态（如缺卡或休息）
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
     * 记录原始打卡数据并更新当日考勤
     */
    private ResponseEntity<Map<String, Object>> performPunch(Long userId, PunchType type) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在: " + userId));

        // 1. 保存原始打卡记录
        AttendanceRecord record = new AttendanceRecord(user, type);
        recordRepository.save(record);
        
        // 2. 获取或创建当日考勤
        LocalDate today = LocalDate.now(zone);
        DailyAttendance daily = dailyRepository.findByUserAndDate(user, today)
                .orElseGet(() -> {
                    DailyAttendance da = new DailyAttendance();
                    da.setUser(user);
                    da.setDate(today);
                    return da;
                });

        if (type == PunchType.IN) {
            // 上班打卡：只记录最早的一次
            if (daily.getCheckIn() == null) {
                daily.setCheckIn(record.getTimestamp());
            }
        } else {
            // 下班打卡：总是更新为最新一次
            // 如果已有下班记录，再次打卡标记为已修正
            if (daily.getCheckOut() != null) {
                daily.setIsModified(true);
            }
            daily.setCheckOut(record.getTimestamp());
        }

        // 3. 重新计算状态
        String status = statusService.calculateStatus(user, today, daily.getCheckIn(), daily.getCheckOut());
        daily.setStatus(status);

        // 4. 计算工时
        if (daily.getCheckIn() != null && daily.getCheckOut() != null) {
             long mins = ChronoUnit.MINUTES.between(daily.getCheckIn(), daily.getCheckOut());
             daily.setWorkTimeMinutes((int) mins);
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

    // 构建今日概览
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
        todaySummary.put("firstIn", firstIn);
        todaySummary.put("lastOut", lastOut);
        todaySummary.put("workedMinutes", workedMinutes);
        todaySummary.put("isModified", isModified);

        return todaySummary;
    }

    // 构建最近历史记录
    private List<Map<String, Object>> buildRecentHistory(User user, LocalDate today, int days) {
        List<Map<String, Object>> history = new ArrayList<>();
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        
        LocalDate startDay = today.minusDays(days);
        // 查询最近几天的记录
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
                
                // 转换状态给前端显示
                item.put("checkInStatus", status.contains("Late") ? "late" : "normal");
                item.put("checkOutStatus", status.contains("Early") ? "early" : (status.contains("Overtime") ? "overtime" : "normal"));

                history.add(item);
            }
        }
        return history;
    }

    // 计算连续出勤天数
    private int calculateWorkStreak(User user, LocalDate today) {
        int streak = 0;
        LocalDate cursor = today;
        
        while (true) {
             Optional<DailyAttendance> da = dailyRepository.findByUserAndDate(user, cursor);
             boolean present = da.isPresent() && da.get().getCheckIn() != null;
             
             if (!present) {
                 // 如果是今天且还没打卡，不中断连续计算，继续往前看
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

    // 构建周视图状态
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
                     status = statusService.calculateStatus(user, day, null, null);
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

    // 计算月度概览（工时等）
    private Map<String, Object> calculateMonthlyOverview(User user, LocalDate today) {
        YearMonth currentMonth = YearMonth.from(today);
        LocalDate startOfMonth = currentMonth.atDay(1);
        List<DailyAttendance> records = dailyRepository.findByUserIdAndDateBetween(user.getId(), startOfMonth, today);
        
        long totalMinutes = records.stream()
                .mapToLong(r -> r.getWorkTimeMinutes() != null ? r.getWorkTimeMinutes() : 0)
                .sum();
        
        Map<String, Object> map = new HashMap<>();
        map.put("attendanceRate", 0.0); // 暂未实现复杂计算
        map.put("punctualityRate", 0.0);
        map.put("totalWorkedMinutes", totalMinutes);
        return map;
    }
}
