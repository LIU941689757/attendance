package com.liuyuxi.attendance.calendar;

import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

/**
 * 20250601  日历控制器
 * 20250601  提供节假日查询功能，用于前端日历展示和后端考勤状态计算
 */
@RestController
@RequestMapping("/api/calendar")
@CrossOrigin(origins = "http://localhost:5173")
public class CalendarController {

    private final JapanHolidayRepository holidayRepository;

    public CalendarController(JapanHolidayRepository holidayRepository) {
        this.holidayRepository = holidayRepository;
    }

    /**
     * 20250601  获取节假日列表
     * 20250601  查询指定年份的所有节假日配置
     * 
     * @param year 20250601  年份 (如 2026)
     * @return     20250601  节假日对象列表
     */
    @GetMapping("/events")
    public List<JapanHoliday> getEvents(@RequestParam int year) {
        LocalDate start = LocalDate.of(year, 1, 1);
        LocalDate end = LocalDate.of(year, 12, 31);
        return holidayRepository.findByDateBetween(start, end);
    }
}
