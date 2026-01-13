package com.liuyuxi.attendance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.CrossOrigin;  // 引入这个

@SpringBootApplication
@CrossOrigin(origins = "http://localhost:5173")  // 允许 5173 端口访问
public class AttendanceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AttendanceApplication.class, args);
    }
}