package com.liuyuxi.attendance.calendar;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface JapanHolidayRepository extends JpaRepository<JapanHoliday, LocalDate> {
    List<JapanHoliday> findByDateBetween(LocalDate start, LocalDate end);
}
