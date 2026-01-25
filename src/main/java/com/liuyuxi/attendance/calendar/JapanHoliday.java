package com.liuyuxi.attendance.calendar;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * 节假日实体 (Japan Holiday Entity)
 * <p>
 * 映射 "japan_holidays" 表。
 * 用于存储日本（或系统所在地区）的公共节假日信息。
 * 系统在计算考勤状态时，会检查日期是否为此表中记录的节假日，从而判断是否需要出勤。
 * </p>
 */
@Entity
@Table(name = "japan_holidays")
public class JapanHoliday {

    /**
     * 节假日日期 (Date)
     * <p>
     * 作为主键，确保同一天只能有一个节假日记录。
     * </p>
     */
    @Id
    private LocalDate date;

    /**
     * 节日名称 (Name)
     * <p>
     * 例如："元旦", "春分", "昭和之日" 等。
     * </p>
     */
    private String name;

    public JapanHoliday() {
    }

    public JapanHoliday(LocalDate date, String name) {
        this.date = date;
        this.name = name;
    }

    // --- Getter 和 Setter 方法 ---
    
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
