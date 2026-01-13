package com.liuyuxi.attendance.clock;

import com.liuyuxi.attendance.record.AttendanceRecord;
import com.liuyuxi.attendance.record.AttendanceRecordRepository;
import com.liuyuxi.attendance.record.PunchType;
import com.liuyuxi.attendance.user.User;
import com.liuyuxi.attendance.user.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/clock")
@CrossOrigin(origins = "http://localhost:5173")
public class ClockController {

    private final UserRepository userRepository;
    private final AttendanceRecordRepository recordRepository;

    public ClockController(UserRepository userRepository, AttendanceRecordRepository recordRepository) {
        this.userRepository = userRepository;
        this.recordRepository = recordRepository;
    }

    @PostMapping("/in")
    public ResponseEntity<Map<String, Object>> clockIn(@RequestHeader("X-User-Id") Long userId) {
        return performPunch(userId, PunchType.IN);
    }

    @PostMapping("/out")
    public ResponseEntity<Map<String, Object>> clockOut(@RequestHeader("X-User-Id") Long userId) {
        return performPunch(userId, PunchType.OUT);
    }

    private ResponseEntity<Map<String, Object>> performPunch(Long userId, PunchType type) {
        // 从 userId 找用户
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在: " + userId));

        AttendanceRecord record = new AttendanceRecord(user, type);
        recordRepository.save(record);

        Map<String, Object> response = new HashMap<>();
        response.put("userId", userId);
        response.put("type", type.name());
        response.put("timestamp", record.getTimestamp());
        response.put("message", "打卡成功");

        return ResponseEntity.ok(response);
    }
}