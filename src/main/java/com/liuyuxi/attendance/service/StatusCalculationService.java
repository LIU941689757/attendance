package com.liuyuxi.attendance.service;

import com.liuyuxi.attendance.calendar.JapanHolidayRepository;
import com.liuyuxi.attendance.user.User;
import org.springframework.stereotype.Service;

import java.time.*;

@Service
public class StatusCalculationService {

    private final JapanHolidayRepository holidayRepository;
    private final ZoneId zone = ZoneId.of("Asia/Shanghai");

    public StatusCalculationService(JapanHolidayRepository holidayRepository) {
        this.holidayRepository = holidayRepository;
    }

    public String calculateStatus(User user, LocalDate date, Instant checkIn, Instant checkOut) {
        // 1. Check if it is a holiday or weekend
        boolean isWeekend = date.getDayOfWeek() == DayOfWeek.SATURDAY || date.getDayOfWeek() == DayOfWeek.SUNDAY;
        boolean isHoliday = holidayRepository.existsById(date);
        boolean isRestDay = isWeekend || isHoliday;

        // If it's a rest day
        if (isRestDay) {
            if (checkIn != null || checkOut != null) {
                return "HolidayWork"; 
            }
            return "Holiday"; // Rest day and no work
        }

        // Work day
        if (checkIn == null && checkOut == null) {
            return "Absent"; // 缺卡 (完全没记录)
        }
        
        if (checkIn == null || checkOut == null) {
            return "Missing"; // 缺卡 (缺一)
        }

        LocalTime startThreshold = user.getWorkStartTime() != null ? user.getWorkStartTime() : LocalTime.of(9, 0);
        LocalTime endThreshold = user.getWorkEndTime() != null ? user.getWorkEndTime() : LocalTime.of(17, 30);

        boolean isLate = false;
        boolean isEarly = false;
        boolean isOvertime = false;

        LocalTime inTime = checkIn.atZone(zone).toLocalTime();
        LocalTime outTime = checkOut.atZone(zone).toLocalTime();

        // Check In - Late Logic
        if (inTime.isAfter(startThreshold)) {
            isLate = true;
        }

        // Check Out - Early Logic
        if (outTime.isBefore(endThreshold)) {
            isEarly = true;
        }
        
        // Check Out - Overtime Logic (End + 15 mins)
        if (outTime.isAfter(endThreshold.plusMinutes(15))) {
            isOvertime = true;
        }

        // Priority: Missing > Late > Early > Overtime > Normal
        // However, user said "if ... > 15min then Overtime". But usually Late/Early are negative.
        // Let's return the most severe negative status first, or Overtime if it's the dominant feature?
        // If someone is Late AND Overtime, maybe they made up for it?
        // Let's stick to single status for now based on severity.
        // Or if user wants to see "Overtime", maybe it has priority if not Early?
        // Let's assume:
        // 1. If Early -> Early (Negative)
        // 2. If Late -> Late (Negative)
        // 3. If Overtime -> Overtime (Positive/Extra)
        // 4. Normal
        
        if (isEarly) return "Early";
        if (isLate) return "Late";
        if (isOvertime) return "Overtime";

        return "Normal";
    }
}
