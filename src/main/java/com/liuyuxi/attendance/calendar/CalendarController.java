package com.liuyuxi.attendance.calendar;

import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

/**
 * 日历控制器
 * 提供节假日查询功能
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
     * 获取节假日
     * 查询指定年份的所有节假日
     */
    @GetMapping("/events")
    public List<JapanHoliday> getEvents(@RequestParam int year) {
        LocalDate start = LocalDate.of(year, 1, 1);
        LocalDate end = LocalDate.of(year, 12, 31);
        return holidayRepository.findByDateBetween(start, end);
    }
}
