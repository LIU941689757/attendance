package com.liuyuxi.attendance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.CrossOrigin;

/**
 * 20250501  考勤系统启动类
 * 20250501  Spring Boot 应用程序入口
 */
@SpringBootApplication
@CrossOrigin(origins = "http://localhost:5173")  // 20250501  允许前端开发服务器跨域访问
public class AttendanceApplication {

    /**
     * 20250501  应用主入口
     * 
     * @param args 20250501  命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(AttendanceApplication.class, args);
    }
}