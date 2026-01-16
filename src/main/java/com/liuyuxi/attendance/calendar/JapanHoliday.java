package com.liuyuxi.attendance.calendar;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "japan_holidays")
public class JapanHoliday {

    @Id
    private LocalDate date;

    private String name;

    public JapanHoliday() {
    }

    public JapanHoliday(LocalDate date, String name) {
        this.date = date;
        this.name = name;
    }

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
