package com.liuyuxi.attendance.record;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface DailyAttendanceRepository extends JpaRepository<DailyAttendance, Long> {
    List<DailyAttendance> findByUserIdAndDateBetween(Long userId, LocalDate startDate, LocalDate endDate);
    
    java.util.Optional<DailyAttendance> findByUserAndDate(com.liuyuxi.attendance.user.User user, LocalDate date);
}
