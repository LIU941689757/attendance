package com.liuyuxi.attendance.service;

import com.liuyuxi.attendance.calendar.JapanHolidayRepository;
import com.liuyuxi.attendance.user.User;
import org.springframework.stereotype.Service;

import java.time.*;

/**
 * 20250610  考勤状态计算服务
 * 20250610  负责根据打卡时间、节假日及用户配置判定每日考勤状态
 */
@Service
public class StatusCalculationService {

    private final JapanHolidayRepository holidayRepository;
    // 20251101  直接使用服务器系统默认时区（日本时间）
    private final ZoneId zone = ZoneId.systemDefault();

    public StatusCalculationService(JapanHolidayRepository holidayRepository) {
        this.holidayRepository = holidayRepository;
    }

    /**
     * 20250610  计算考勤状态
     * 
     * @param user     20250610  用户信息（包含工作时间配置）
     * @param date     20250610  考勤日期
     * @param checkIn  20250610  上班打卡时间
     * @param checkOut 20250610  下班打卡时间
     * @return         20250610  状态字符串 (Normal/Late/Early/Absent/Holiday/...)
     */
    public String calculateStatus(User user, LocalDate date, Instant checkIn, Instant checkOut) {
        // 20250610  1. 检查是否为周末或节假日
        boolean isWeekend = date.getDayOfWeek() == DayOfWeek.SATURDAY || date.getDayOfWeek() == DayOfWeek.SUNDAY;
        boolean isHoliday = holidayRepository.existsById(date);
        boolean isRestDay = isWeekend || isHoliday;

        // 20250610  如果是休息日
        if (isRestDay) {
            if (checkIn != null || checkOut != null) {
                return "HolidayWork"; // 20250610  节假日加班
            }
            return "Holiday"; // 20250610  正常休息
        }

        // 20250610  获取用户设定的工作时间阈值 (默认 09:00 - 17:30)
        LocalTime startThreshold = user.getWorkStartTime() != null ? user.getWorkStartTime() : LocalTime.of(9, 0);
        LocalTime endThreshold = user.getWorkEndTime() != null ? user.getWorkEndTime() : LocalTime.of(17, 30);

        LocalDate today = LocalDate.now(zone);
        
        // 20251101  未来日期：显示为"Future"
        if (date.isAfter(today)) {
            return "Future";
        }

        // 20250610  工作日逻辑
        // 20250610  特殊处理：如果是当天，且未完成打卡
        if (date.equals(today)) {
            if (checkIn == null && checkOut == null) {
                LocalTime now = LocalTime.now(zone);
                // 20251101  如果已经过了下班时间，视为缺勤
                if (now.isAfter(endThreshold)) {
                    return "Absent";
                }
                // 20251101  如果过了上班时间，视为迟到
                if (now.isAfter(startThreshold)) {
                    return "Late";
                }
                return "Normal"; // 尚未开始打卡，且未迟到
            }
            if (checkIn != null && checkOut == null) {
                // 已上班打卡，尚未下班
                // 仅判断是否迟到
                LocalTime inTime = checkIn.atZone(zone).toLocalTime();
                if (inTime.isAfter(startThreshold)) {
                    return "Late";
                }
                return "Normal"; // 正常工作中
            }
        }

        if (checkIn == null && checkOut == null) {
            return "Absent"; // 20250610  缺勤 (完全没打卡)
        }
        
        if (checkIn == null || checkOut == null) {
            return "Missing"; // 20250610  缺卡 (有一次打卡记录缺失)
        }

        boolean isLate = false;
        boolean isEarly = false;
        boolean isOvertime = false;

        LocalTime inTime = checkIn.atZone(zone).toLocalTime();
        LocalTime outTime = checkOut.atZone(zone).toLocalTime();

        // 20250610  判定迟到
        if (inTime.isAfter(startThreshold)) {
            isLate = true;
        }

        // 20250610  判定早退
        if (outTime.isBefore(endThreshold)) {
            isEarly = true;
        }
        
        // 20250610  判定加班 (下班时间晚于规定时间15分钟以上)
        if (outTime.isAfter(endThreshold.plusMinutes(15))) {
            isOvertime = true;
        }

        // 20250610  优先级判定: 早退 > 迟到 > 加班 > 正常
        // 20250610  早退和迟到属于负面状态，优先显示
        if (isEarly) return "Early";
        if (isLate) return "Late";
        if (isOvertime) return "Overtime";

        return "Normal";
    }
}
