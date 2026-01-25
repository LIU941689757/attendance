package com.liuyuxi.attendance.service;

import com.liuyuxi.attendance.calendar.JapanHolidayRepository;
import com.liuyuxi.attendance.user.User;
import org.springframework.stereotype.Service;

import java.time.*;

/**
 * 考勤状态计算服务
 *
 * 这是一个核心业务服务类，负责根据用户的打卡时间、工作时间配置以及节假日信息，
 * 判定某一天的具体考勤状态（如正常、迟到、早退、缺勤等）。
 */
@Service
public class StatusCalculationService {

    private final JapanHolidayRepository holidayRepository;
    
    // 统一使用服务器默认时区
    private final ZoneId zone = ZoneId.systemDefault();

    public StatusCalculationService(JapanHolidayRepository holidayRepository) {
        this.holidayRepository = holidayRepository;
    }

    /**
     * 计算考勤状态
     *
     * 根据给定的日期和打卡时间，返回对应的考勤状态字符串。
     *
     * @param user     用户信息（包含工作时间配置：上班时间、下班时间）
     * @param date     考勤日期
     * @param checkIn  上班打卡时间 (Instant)
     * @param checkOut 下班打卡时间 (Instant)
     * @return 状态字符串，可能的值包括：
     *         - Normal: 正常
     *         - Late: 迟到
     *         - Early: 早退
     *         - Absent: 缺勤
     *         - Holiday: 节假日/休息日
     *         - HolidayWork: 节假日加班
     *         - Future: 未来日期
     *         - Missing: 缺卡（只有上班或只有下班）
     *         - Overtime: 加班
     */
    public String calculateStatus(User user, LocalDate date, Instant checkIn, Instant checkOut) {
        // 1. 检查是否为休息日（周末或法定节假日）
        boolean isWeekend = date.getDayOfWeek() == DayOfWeek.SATURDAY || date.getDayOfWeek() == DayOfWeek.SUNDAY;
        boolean isHoliday = holidayRepository.existsById(date);
        boolean isRestDay = isWeekend || isHoliday;

        // 如果是休息日
        if (isRestDay) {
            // 如果有打卡记录，则视为节假日加班
            if (checkIn != null || checkOut != null) {
                return "HolidayWork";
            }
            // 否则为正常休息
            return "Holiday";
        }

        // 2. 获取用户设定的工作时间阈值 (如果未设置，则使用默认值 09:00 - 17:30)
        LocalTime startThreshold = user.getWorkStartTime() != null ? user.getWorkStartTime() : LocalTime.of(9, 0);
        LocalTime endThreshold = user.getWorkEndTime() != null ? user.getWorkEndTime() : LocalTime.of(17, 30);

        LocalDate today = LocalDate.now(zone);
        
        // 3. 处理未来日期
        if (date.isAfter(today)) {
            return "Future";
        }

        // 4. 处理当天的实时状态
        // 如果是今天，且打卡流程尚未结束，需要根据当前时间给出动态状态
        if (date.equals(today)) {
            // 情况A: 尚未打卡
            if (checkIn == null && checkOut == null) {
                LocalTime now = LocalTime.now(zone);
                // 如果当前时间已经超过了下班时间，视为缺勤
                if (now.isAfter(endThreshold)) {
                    return "Absent";
                }
                // 如果当前时间已经超过了上班时间，视为迟到
                if (now.isAfter(startThreshold)) {
                    return "Late";
                }
                return "Normal"; // 还没到上班时间或正好在上班前，暂显示正常
            }
            // 情况B: 已上班打卡，但未下班
            if (checkIn != null && checkOut == null) {
                // 检查上班时间是否迟到
                LocalTime inTime = checkIn.atZone(zone).toLocalTime();
                if (inTime.isAfter(startThreshold)) {
                    return "Late";
                }
                return "Normal"; // 正常工作中
            }
        }

        // 5. 处理历史日期的状态（或今天已完成打卡的情况）
        
        // 完全没有打卡记录 -> 缺勤
        if (checkIn == null && checkOut == null) {
            return "Absent";
        }
        
        // 只有一次打卡记录 -> 缺卡
        if (checkIn == null || checkOut == null) {
            return "Missing";
        }

        // 6. 综合判定（迟到、早退、加班）
        boolean isLate = false;
        boolean isEarly = false;
        boolean isOvertime = false;

        LocalTime inTime = checkIn.atZone(zone).toLocalTime();
        LocalTime outTime = checkOut.atZone(zone).toLocalTime();

        // 判定迟到：上班打卡时间晚于规定时间
        if (inTime.isAfter(startThreshold)) {
            isLate = true;
        }

        // 判定早退：下班打卡时间早于规定时间
        if (outTime.isBefore(endThreshold)) {
            isEarly = true;
        }
        
        // 判定加班：下班时间晚于规定时间15分钟以上
        if (outTime.isAfter(endThreshold.plusMinutes(15))) {
            isOvertime = true;
        }

        // 7. 确定最终状态优先级
        // 通常负面状态（早退、迟到）优先级高于正面状态（加班、正常）
        if (isEarly) return "Early";
        if (isLate) return "Late";
        if (isOvertime) return "Overtime";

        return "Normal";
    }
}
