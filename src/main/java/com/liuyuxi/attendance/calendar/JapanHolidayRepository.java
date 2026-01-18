package com.liuyuxi.attendance.calendar;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

/**
 * 20250601  节假日数据访问接口
 */
public interface JapanHolidayRepository extends JpaRepository<JapanHoliday, LocalDate> {
    
    /**
     * 20250601  查询指定日期范围内的所有节假日
     * 
     * @param start 20250601  开始日期
     * @param end   20250601  结束日期
     * @return      20250601  节假日列表
     */
    List<JapanHoliday> findByDateBetween(LocalDate start, LocalDate end);
}
