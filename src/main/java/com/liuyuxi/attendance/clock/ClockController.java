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

    @PostMapping("/in")
    public ResponseEntity<Map<String, Object>> clockIn(@RequestHeader("X-User-Id") Long userId) {
        return performPunch(userId, PunchType.IN);
    }

    @PostMapping("/out")
    public ResponseEntity<Map<String, Object>> clockOut(@RequestHeader("X-User-Id") Long userId) {
        return performPunch(userId, PunchType.OUT);
    }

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
        
        // Fetch or Create DailyAttendance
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

        // Create Correction Record
        AttendanceCorrection correction = new AttendanceCorrection();
        correction.setDailyAttendance(daily);
        correction.setOriginalCheckIn(daily.getCheckIn());
        correction.setOriginalCheckOut(daily.getCheckOut());
        correction.setReason(reason);
        correction.setOperatorId(userId);

        // Parse new times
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

        // Update DailyAttendance
        daily.setCheckIn(newCheckIn);
        daily.setCheckOut(newCheckOut);
        daily.setIsModified(true);
        daily.setCorrectionReason(reason);

        // Recalculate Status
        String status = statusService.calculateStatus(user, date, newCheckIn, newCheckOut);
        
        // Add "Corrected_" prefix to status if it's not Normal, or maybe just always?
        // User said: "状态要变为已补卡再加上是迟到还是早退加班之类的" -> e.g. "已补卡-迟到"
        // Let's store logic: if modified, maybe we rely on `isModified` flag in frontend, 
        // BUT user asked for status change. 
        // Let's prepend "Corrected" to status in DB. 
        // Example: "Late" -> "CorrectedLate", "Normal" -> "CorrectedNormal"
        // Or better, let's just save the raw status calculated by service, 
        // AND relying on isModified=true.
        // Wait, user explicitly said: "状态要变为已补卡..." 
        // If I change status string, I need to update frontend map.
        // Let's stick to standard status from calculation service, 
        // BUT since `isModified` is true, frontend can display "已补卡" badge.
        // HOWEVER, if the requirement is strict "Status must be Corrected...", 
        // I will update the status string.
        // Let's try to map it to a new set of statuses or just use the "isModified" flag combined with status in frontend?
        // "状态要变为已补卡再加上是迟到还是早退..."
        // I'll update the status to "Corrected" + status. 
        // e.g. "CorrectedLate", "CorrectedNormal".
        
        daily.setStatus("Corrected" + status);

        // Recalculate Work Time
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

    @PostMapping("/leave")
    public ResponseEntity<Map<String, Object>> leave(
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody Map<String, Object> payload) {
        
        System.out.println("Received leave request. User: " + userId + ", Payload: " + payload);

        try {
            List<String> dates = (List<String>) payload.get("dates");
            String type = (String) payload.get("type"); // sick, annual, etc.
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
                // Only cancel if it is indeed a Leave status
                if ("Leave".equals(da.getStatus())) {
                    // Recalculate status based on existing punches (if any)
                    String status = statusService.calculateStatus(user, date, da.getCheckIn(), da.getCheckOut());
                    da.setStatus(status);
                    da.setCorrectionReason(null);
                    // If it was just a leave without punches, isModified should probably be false now?
                    // Or keep it true if it was corrected before?
                    // Let's set it to false if checkIn/Out are null, assuming it returns to default state.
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

        // Query DailyAttendanceRepository
        List<DailyAttendance> daList = dailyRepository.findByUserIdAndDateBetween(userId, startOfMonth, endOfMonth);
        Map<LocalDate, DailyAttendance> daMap = daList.stream()
                .collect(Collectors.toMap(DailyAttendance::getDate, da -> da));

        List<Map<String, Object>> historyList = new ArrayList<>();
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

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
                // If no record, calculate what it should be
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

    private ResponseEntity<Map<String, Object>> performPunch(Long userId, PunchType type) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在: " + userId));

        // 1. Save Raw Record
        AttendanceRecord record = new AttendanceRecord(user, type);
        recordRepository.save(record);
        
        // 2. Upsert DailyAttendance
        LocalDate today = LocalDate.now(zone);
        DailyAttendance daily = dailyRepository.findByUserAndDate(user, today)
                .orElseGet(() -> {
                    DailyAttendance da = new DailyAttendance();
                    da.setUser(user);
                    da.setDate(today);
                    return da;
                });

        if (type == PunchType.IN) {
            // First punch logic
            if (daily.getCheckIn() == null) {
                daily.setCheckIn(record.getTimestamp());
            }
        } else {
            // Last punch logic
            daily.setCheckOut(record.getTimestamp());
        }

        // Recalculate Status
        String status = statusService.calculateStatus(user, today, daily.getCheckIn(), daily.getCheckOut());
        daily.setStatus(status);

        // Calculate WorkTime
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

    // --- Helpers ---

    private Map<String, Object> buildTodaySummary(User user, LocalDate day) {
        Optional<DailyAttendance> daOpt = dailyRepository.findByUserAndDate(user, day);
        
        Instant firstIn = null;
        Instant lastOut = null;
        long workedMinutes = 0;

        if (daOpt.isPresent()) {
            DailyAttendance da = daOpt.get();
            firstIn = da.getCheckIn();
            lastOut = da.getCheckOut();
            workedMinutes = da.getWorkTimeMinutes() != null ? da.getWorkTimeMinutes() : 0;
        }

        Map<String, Object> todaySummary = new HashMap<>();
        todaySummary.put("firstIn", firstIn);
        todaySummary.put("lastOut", lastOut);
        todaySummary.put("workedMinutes", workedMinutes);

        return todaySummary;
    }

    private List<Map<String, Object>> buildRecentHistory(User user, LocalDate today, int days) {
        List<Map<String, Object>> history = new ArrayList<>();
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        
        LocalDate startDay = today.minusDays(days);
        // Change: include today so we don't miss recent records if timezone logic is tricky, 
        // but typically "history" means past. 
        // User says "16th (yesterday)" is missing.
        // Let's verify the query range: findByUserIdAndDateBetween(id, startDay, today.minusDays(1))
        // If today is 17th, minusDays(1) is 16th.
        // findByUserIdAndDateBetween is typically "inclusive" for start but depends on implementation for end?
        // Spring Data JPA 'Between' is inclusive for both boundaries.
        // So 16th should be included.
        
        // Let's debug by printing the range
        // System.out.println("History range: " + startDay + " to " + today.minusDays(1));

        List<DailyAttendance> das = dailyRepository.findByUserIdAndDateBetween(user.getId(), startDay, today.minusDays(1));
        
        // Sort das by date descending to make sure we process them correctly if we were just iterating, 
        // but here we use a map.
        Map<LocalDate, DailyAttendance> daMap = das.stream().collect(Collectors.toMap(DailyAttendance::getDate, d -> d));

        // Loop from yesterday (1) back to (days) ago
        for (int i = 1; i <= days; i++) {
            LocalDate day = today.minusDays(i);
            DailyAttendance da = daMap.get(day);
            
            // Only add if there is a record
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
                
                // Map frontend status fields
                item.put("checkInStatus", status.contains("Late") ? "late" : "normal");
                item.put("checkOutStatus", status.contains("Early") ? "early" : (status.contains("Overtime") ? "overtime" : "normal"));

                history.add(item);
            }
        }
        return history;
    }

    private int calculateWorkStreak(User user, LocalDate today) {
        int streak = 0;
        LocalDate cursor = today;
        
        while (true) {
             Optional<DailyAttendance> da = dailyRepository.findByUserAndDate(user, cursor);
             boolean present = da.isPresent() && da.get().getCheckIn() != null;
             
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

    private Map<String, Object> calculateMonthlyOverview(User user, LocalDate today) {
        YearMonth currentMonth = YearMonth.from(today);
        LocalDate startOfMonth = currentMonth.atDay(1);
        List<DailyAttendance> records = dailyRepository.findByUserIdAndDateBetween(user.getId(), startOfMonth, today);
        
        long totalMinutes = records.stream()
                .mapToLong(r -> r.getWorkTimeMinutes() != null ? r.getWorkTimeMinutes() : 0)
                .sum();
        
        long daysPresent = records.stream().filter(r -> r.getCheckIn() != null).count();
        
        // Simplified overview
        Map<String, Object> map = new HashMap<>();
        map.put("attendanceRate", 0.0); // Placeholder to avoid complexity
        map.put("punctualityRate", 0.0);
        map.put("totalWorkedMinutes", totalMinutes);
        return map;
    }
}
