package com.liuyuxi.attendance.calendar;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * 节假日实体
 * 存储每年的公共节假日信息，用于判定是否需要考勤
 */
@Entity
@Table(name = "japan_holidays")
public class JapanHoliday {

    /**
     * 节假日日期 (主键)
     */
    @Id
    private LocalDate date;

    /**
     * 节日名称 (如：元旦、春节)
     */
    private String name;

    public JapanHoliday() {
    }

    public JapanHoliday(LocalDate date, String name) {
        this.date = date;
        this.name = name;
    }

    // --- Getters and Setters ---
    
    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
